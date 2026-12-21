package com.hr.ai.domain.analysis.service;

import com.hr.ai.domain.agentaccount.dto.AgentCategoryDto;
import com.hr.ai.domain.agentaccount.dto.AgentUsageSnapshot;
import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.ai.domain.agentaccount.processor.AgentProcessor;
import com.hr.ai.domain.agentaccount.processor.AgentProcessorRegistry;
import com.hr.ai.domain.agentaccount.service.AgentAccountService;
import com.hr.ai.domain.agentaccount.service.AgentTokenEncryptor;
import com.hr.ai.domain.agentinstruction.service.AgentInstructionService;
import com.hr.ai.domain.analysis.dto.AnalysisRun;
import com.hr.ai.domain.analysis.dto.CategoryAnalysisRequest;
import com.hr.ai.domain.analysis.dto.InquiryAnalysisRequest;
import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.data.model.entity.agent.AgentAccount;
import com.hr.core.data.model.entity.agent.AgentSessionType;
import com.hr.core.data.model.entity.agent.AgentType;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.repository.agent.AgentSessionMessageRepository;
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
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.stream.Collectors;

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
    private final AgentSessionMessageRepository agentSessionMessageRepository;

    private final AgentProcessorRegistry agentProcessorRegistry;
    private final AgentTokenEncryptor agentTokenEncryptor;
    private final AgentAccountService agentAccountService;
    private final AgentInstructionService agentInstructionService;
    private final AnalysisPersistenceService analysisPersistenceService;

    /**
     * 고정 문의 세션의 다음 차수 재분석
     */
    public void reanalyze(Long processorId, String question) {
        AnalysisRun run = null;

        try {
            // 저장된 차수와 요청 담당자를 기준으로 재분석 대상을 확인한다.
            InquiryProcessor processor = inquiryProcessorRepository.findReanalysisById(processorId)
                    .orElseThrow(DataNotFoundException::new);
            Inquiry inquiry = processor.getInquiry();
            Long userId = processor.getUser().getId();
            UserSetting setting = userSettingRepository.findByUser_Id(userId).orElse(null);
            AgentType agentType = processor.getAgentSession() != null ? processor.getAgentSession().getAgentType()
                    : setting == null || setting.getAgentType() == null ? AgentType.CODEX : setting.getAgentType();
            AgentAccount account = agentAccountRepository.findAvailableAccount(agentType, userId)
                    .orElseThrow(() -> new DataNotFoundException("사용 가능한 AI 계정이 없음"));
            Long projectId = inquiry.getProject().getId();
            GitRepository gitRepository = gitRepositoryRepository.findFirstByProject_IdOrderBySortOrderAscIdAsc(projectId)
                    .orElseThrow(() -> new DataNotFoundException("프로젝트 Git 저장소를 찾을 수 없음"));

            // 추가 질문이 비어도 기존 세션의 최근 대화에 근거해 보고서를 갱신한다.
            run = analysisPersistenceService.beginInquiry(processorId, account,
                    setting == null ? null : setting.getModel(), setting == null ? null : setting.getReasoningEffort());
            String transcript = agentSessionMessageRepository
                    .findByAgentSession_IdAndMessageTypeOrderByCreatedAtDescIdDesc(run.getSessionId(), "CHAT", PageRequest.of(0, 12))
                    .reversed().stream().map(message -> message.getRole() + ": " + message.getContent()
                            .substring(0, Math.min(message.getContent().length(), 3000)))
                    .collect(Collectors.joining("\n"));
            String context = "기존 문의 대화와 이전 분석을 바탕으로 원인을 재분석하세요. 실제 수정은 하지 마세요.\n"
                    + transcript;

            if (question != null && !question.isBlank()) {
                context += "\n추가 질문: " + question.strip();
            }

            InquiryAnalysisRequest request = InquiryAnalysisRequest.builder()
                    .accessToken(agentTokenEncryptor.decrypt(account.getAccessToken()))
                    .inquiryId(inquiry.getId()).sessionId(run.getExternalSessionId())
                    .workDirectory(gitRepository.getLocalPath()).title(inquiry.getTitle()).contents(inquiry.getContent())
                    .addContents(context).companyInstructions(agentInstructionService.analysisInstructions(projectId)).build();
            analysisPersistenceService.start(run);
            AgentResponse<InquiryAnalysisResponse> result = agentProcessorRegistry.processor(agentType).inquiryAnalysis(request);
            analysisPersistenceService.completeInquiry(run, result);
            recordAccountUsage(account.getId(), result.getAccountUsage());
        } catch (RuntimeException exception) {
            // 재분석 결과 대신 실패 사유를 새 차수에 기록한다.
            String reason = exception instanceof BusinessException ? exception.getMessage()
                    : "문의 재분석 처리 중 오류가 발생했습니다.";
            analysisPersistenceService.fail(processorId, run, reason);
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
