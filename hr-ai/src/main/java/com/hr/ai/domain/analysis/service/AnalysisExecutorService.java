package com.hr.ai.domain.analysis.service;

import com.hr.ai.domain.agentaccount.dto.AgentCategoryDto;
import com.hr.ai.domain.agentaccount.dto.AgentUsageSnapshot;
import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryReanalysisResponse;
import com.hr.ai.domain.agentaccount.processor.AgentProcessor;
import com.hr.ai.domain.agentaccount.processor.AgentProcessorRegistry;
import com.hr.ai.domain.agentaccount.service.AgentAccountService;
import com.hr.ai.domain.agentaccount.service.AgentTokenEncryptor;
import com.hr.ai.domain.agentinstruction.service.AgentInstructionService;
import com.hr.ai.domain.analysis.dto.AnalysisRun;
import com.hr.ai.domain.analysis.dto.CategoryAnalysisRequest;
import com.hr.ai.domain.analysis.dto.InquiryAnalysisRequest;
import com.hr.ai.domain.analysis.dto.InquiryReanalysisRequest;
import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.data.model.entity.agent.AgentAccount;
import com.hr.core.data.model.entity.agent.AgentExecution;
import com.hr.core.data.model.entity.agent.AgentSessionType;
import com.hr.core.data.model.entity.agent.AgentType;
import com.hr.core.data.repository.agent.AgentExecutionRepository;
import com.hr.core.data.repository.processor.InquiryProcessorRepository;
import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryCategory;
import com.hr.core.data.model.entity.project.GitRepository;
import com.hr.core.data.model.entity.user.UserSetting;
import com.hr.core.data.repository.agentaccount.AgentAccountRepository;
import com.hr.core.data.repository.inquiry.InquiryCategoryRepository;
import com.hr.core.data.repository.inquiry.InquiryRepository;
import com.hr.core.data.repository.project.GitRepositoryRepository;
import com.hr.core.data.repository.user.UserSettingRepository;
import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.excutor.AnalysisExecutor;
import com.hr.core.global.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 문의 등록 후 카테고리 판정과 최초 분석을 순서대로 실행한다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AnalysisExecutorService implements AnalysisExecutor {

    private final UserSettingRepository userSettingRepository;
    private final AgentAccountRepository agentAccountRepository;
    private final GitRepositoryRepository gitRepositoryRepository;

    private final InquiryRepository inquiryRepository;
    private final InquiryCategoryRepository inquiryCategoryRepository;
    private final InquiryProcessorRepository inquiryProcessorRepository;
    private final AgentExecutionRepository agentExecutionRepository;

    private final AgentProcessorRegistry agentProcessorRegistry;
    private final AgentTokenEncryptor agentTokenEncryptor;
    private final AgentAccountService agentAccountService;
    private final AgentInstructionService agentInstructionService;
    private final AnalysisPersistenceService analysisPersistenceService;

    /**
     * 고정 문의 세션의 현재 차수 재분석
     */
    public void reanalyze(Long processorId, Long executionId, String additionalInstructions) {
        try {
            // 접수된 실행 이력에서 요청자, 고정 세션, 실행 계정을 가져온다.
            AgentExecution execution = agentExecutionRepository.findReanalysisById(executionId)
                    .orElseThrow(DataNotFoundException::new);
            Inquiry inquiry = execution.getInquiryProcessor().getInquiry();
            AgentAccount account = execution.getAgentAccount();
            AgentType agentType = execution.getAgentSession().getAgentType();
            Long projectId = inquiry.getProject().getId();
            GitRepository gitRepository = gitRepositoryRepository.findFirstByProject_IdOrderBySortOrderAscIdAsc(projectId)
                    .orElseThrow(() -> new DataNotFoundException("프로젝트 Git 저장소를 찾을 수 없음"));

            // 기존 Codex 세션을 재개하고 선택 차수의 DB 보고서를 변경 기준으로 사용한다.
            AnalysisRun run = AnalysisRun.builder().executionId(executionId)
                    .sessionId(execution.getAgentSession().getId())
                    .externalSessionId(execution.getAgentSession().getExternalSessionId()).build();
            InquiryAnalysisResponse previousReport = analysisPersistenceService.previousReport(processorId);
            InquiryReanalysisRequest request = InquiryReanalysisRequest.builder()
                    .accessToken(agentTokenEncryptor.decrypt(account.getAccessToken()))
                    .inquiryId(inquiry.getId()).processorId(processorId).sessionId(run.getExternalSessionId())
                    .workDirectory(gitRepository.getLocalPath()).title(inquiry.getTitle()).contents(inquiry.getContent())
                    .previousReport(previousReport).additionalInstructions(additionalInstructions)
                    .companyInstructions(agentInstructionService.analysisInstructions(projectId)).build();
            analysisPersistenceService.start(run);
            AgentResponse<InquiryReanalysisResponse> result = agentProcessorRegistry.processor(agentType).inquiryReanalysis(request);
            analysisPersistenceService.completeReanalysis(run, previousReport, result);
            recordAccountUsage(account.getId(), result.getAccountUsage());
        } catch (RuntimeException exception) {
            // 실패해도 현재 차수의 기존 보고서와 예상 작업은 보존한다.
            String reason = exception instanceof BusinessException ? exception.getMessage()
                    : "문의 재분석 처리 중 오류가 발생했습니다.";
            analysisPersistenceService.failReanalysis(processorId, executionId, reason);
            throw exception;
        }
    }

    /**
     * 문의 최초 분석
     */
    @Override
    public void analyzeInquiry(Long inquiryId) {
        // 준비 도중 실패해도 사유를 남길 수 있도록 분석 차수를 먼저 저장한다.
        CustomUserDetails userDetails = AuthUtil.auth();

        Long processorId = analysisPersistenceService.requestInquiry(inquiryId, userDetails.getId());

        if (processorId == null) {
            return;
        }

        AnalysisRun run = null;

        try {
            // 누락된 분석 준비 데이터는 대상별 사유를 반환한다.
            Inquiry inquiry = inquiryRepository.findById(inquiryId)
                    .orElseThrow(() -> new DataNotFoundException("분석 대상 문의를 찾을 수 없음"));

            UserSetting userSetting = userSettingRepository.findByUser_Id(userDetails.getId())
                    .orElseThrow(() -> new DataNotFoundException("사용자 AI 설정을 찾을 수 없음"));

            // 이미 열린 문의 세션은 사용자가 기본 Agent를 바꿔도 같은 유형을 유지한다.
            AgentType agentType = inquiryProcessorRepository
                    .findFirstByInquiry_IdAndAgentSession_SessionTypeAndAgentSession_UseYnTrueOrderByWorkNoDesc(
                            inquiryId, AgentSessionType.INQUIRY_WORK)
                    .map(processor -> processor.getAgentSession().getAgentType()).orElse(userSetting.getAgentType());
            AgentAccount agentAccount = agentAccountRepository.findAvailableAccount(agentType, userDetails.getId())
                    .orElseThrow(() -> new DataNotFoundException("사용 가능한 AI 계정이 없음"));

            GitRepository gitRepository = gitRepositoryRepository
                    .findFirstByProject_IdOrderBySortOrderAscIdAsc(inquiry.getProject().getId())
                    .orElseThrow(() -> new DataNotFoundException("프로젝트 Git 저장소를 찾을 수 없음"));

            AgentProcessor agentProcessor = agentProcessorRegistry.processor(agentType);

            String accessToken = agentTokenEncryptor.decrypt(agentAccount.getAccessToken());

            List<InquiryCategory> categories = inquiryCategoryRepository.findByUseYnTrueOrderBySortOrderAscIdAsc();

            if (categories.isEmpty()) {
                throw new DataNotFoundException("문의 카테고리 목록 조회 실패");
            }

            String categoryContext = null;

            // 선택할 분류가 있으면 프로젝트 공통 세션에서 먼저 판정한다.
            run = analysisPersistenceService.beginCategory(inquiryId, agentAccount,
                    userDetails.getId(), userSetting.getModel(), userSetting.getReasoningEffort());

            List<AgentCategoryDto> options = categories.stream().map(category -> AgentCategoryDto.builder()
                    .id(category.getId())
                    .categoryCode(category.getCategoryCode())
                    .categoryName(category.getCategoryName())
                    .description(category.getDescription())
                    .level(category.getLevel())
                    .parentInquiryCategoryId(category.getParentInquiryCategory() == null
                            ? null : category.getParentInquiryCategory().getId())
                    .build()).toList();

            CategoryAnalysisRequest categoryRequest = CategoryAnalysisRequest.builder()
                    .accessToken(accessToken)
                    .projectId(inquiry.getProject().getId())
                    .sessionId(run.getExternalSessionId())
                    .workDirectory(gitRepository.getLocalPath())
                    .categories(options)
                    .title(inquiry.getTitle())
                    .contents(inquiry.getContent())
                    .build();

            analysisPersistenceService.start(run);
            AgentResponse<Long> categoryResult = agentProcessor.inquiryCategoryAnalysis(categoryRequest);

            // 목록 밖의 ID는 저장 단계에서 거부한다.
            analysisPersistenceService.completeCategory(inquiryId, run, categoryResult,
                    categories.stream().map(InquiryCategory::getId).toList());

            run = null;

            //분석 계정의 최신 한도 저장
            recordAccountUsage(agentAccount.getId(), categoryResult.getAccountUsage());

            categoryContext = categories.stream()
                    .filter(category -> category.getId().equals(categoryResult.getData()))
                    .findFirst()
                    .map(category -> "선택된 카테고리: " + category.getCategoryName())
                    .orElse(null);

            // 문의 프로젝트의 활성 회사 지침을 최초 분석 요청에 전달한다.
            String companyInstructions = agentInstructionService.analysisInstructions(inquiry.getProject().getId());

            // 미리 생성한 차수에 문의 작업 세션과 실행을 연결한다.
            run = analysisPersistenceService.beginInquiry(processorId, agentAccount,
                    userSetting.getModel(), userSetting.getReasoningEffort());

            InquiryAnalysisRequest inquiryRequest = InquiryAnalysisRequest.builder()
                    .accessToken(accessToken)
                    .inquiryId(inquiryId)
                    .sessionId(run.getExternalSessionId())
                    .workDirectory(gitRepository.getLocalPath())
                    .title(inquiry.getTitle())
                    .contents(inquiry.getContent())
                    .addContents(categoryContext)
                    .companyInstructions(companyInstructions)
                    .build();

            analysisPersistenceService.start(run);

            AgentResponse<InquiryAnalysisResponse> analysisResult = agentProcessor.inquiryAnalysis(inquiryRequest);

            analysisPersistenceService.completeInquiry(run, analysisResult);

            // 분석 계정의 최신 한도 저장
            recordAccountUsage(agentAccount.getId(), analysisResult.getAccountUsage());
        } catch (Exception exception) {
            // 업무 예외에는 화면에 보여 줄 실패 사유가 들어 있다.
            String reason = exception instanceof BusinessException
                    ? exception.getMessage() : "문의 분석 처리 중 오류가 발생했습니다.";

            // 실패 이력 저장 오류도 원래 분석 예외와 함께 확인할 수 있게 한다.
            try {
                analysisPersistenceService.fail(processorId, run, reason);
            } catch (RuntimeException persistenceException) {
                exception.addSuppressed(persistenceException);
            }
            throw exception;
        }
    }

    /**
     * 분석 계정의 최신 한도 저장
     */
    private void recordAccountUsage(Long accountId, AgentUsageSnapshot usage) {

        if (usage == null) {
            return;
        }

        // 계정 통계 저장 실패가 이미 완료된 분석 결과에 영향을 주지 않게 한다.
        try {
            agentAccountService.recordUsage(accountId, usage);
        } catch (RuntimeException exception) {
            log.warn("Agent 계정 사용량 저장 실패: accountId={}, errorType={}",
                    accountId, exception.getClass().getSimpleName());
        }
    }
}
