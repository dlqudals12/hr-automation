package com.hr.ai.domain.analysis.executor;

import com.hr.ai.domain.agentaccount.dto.AgentCategoryDto;
import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.ai.domain.agentaccount.processor.AgentProcessor;
import com.hr.ai.domain.agentaccount.processor.AgentProcessorRegistry;
import com.hr.ai.domain.agentaccount.service.AgentTokenEncryptor;
import com.hr.ai.domain.analysis.dto.AnalysisRun;
import com.hr.ai.domain.analysis.service.AnalysisPersistenceService;
import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.data.model.entity.agent.AgentAccount;
import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryCategory;
import com.hr.core.data.model.entity.inquiry.ProcessorStatus;
import com.hr.core.data.model.entity.project.GitRepository;
import com.hr.core.data.model.entity.user.UserSetting;
import com.hr.core.data.repository.agentaccount.AgentAccountRepository;
import com.hr.core.data.repository.inquiry.InquiryCategoryRepository;
import com.hr.core.data.repository.inquiry.InquiryRepository;
import com.hr.core.data.repository.processor.InquiryProcessorRepository;
import com.hr.core.data.repository.project.GitRepositoryRepository;
import com.hr.core.data.repository.user.UserSettingRepository;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.excutor.InitialAnalysisExecutor;
import com.hr.core.global.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 문의 등록 후 카테고리 판정과 최초 분석을 순서대로 실행한다.
 */
@Service
@RequiredArgsConstructor
public class InitialAnalysisExecutorImpl implements InitialAnalysisExecutor {

    private final UserSettingRepository userSettingRepository;
    private final AgentAccountRepository agentAccountRepository;
    private final GitRepositoryRepository gitRepositoryRepository;

    private final InquiryRepository inquiryRepository;
    private final InquiryCategoryRepository inquiryCategoryRepository;
    private final InquiryProcessorRepository inquiryProcessorRepository;

    private final AgentProcessorRegistry agentProcessorRegistry;
    private final AgentTokenEncryptor agentTokenEncryptor;
    private final AnalysisPersistenceService analysisPersistenceService;

    /**
     * 문의 최초 분석
     */
    @Override
    public void analyzeInquiry(Long inquiryId) {
        // 중복 등록 이벤트가 이미 분석 중이거나 완료된 차수를 다시 만들지 않게 한다.
        boolean alreadyStarted = inquiryProcessorRepository.findFirstByInquiry_IdOrderByWorkNoDesc(inquiryId)
                .map(processor -> processor.getStatus() != ProcessorStatus.FAILED)
                .orElse(false);

        if (alreadyStarted) {
            return;
        }

        // 등록 이벤트의 인증 사용자와 문의를 기준으로 분석 대상을 고정한다.
        CustomUserDetails userDetails = AuthUtil.auth();
        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(DataNotFoundException::new);

        UserSetting userSetting = userSettingRepository.findByUser_Id(userDetails.getId())
                .orElseThrow(DataNotFoundException::new);

        AgentAccount agentAccount = agentAccountRepository.findAvailableAccount(userSetting.getAgentType())
                .orElseThrow(DataNotFoundException::new);

        GitRepository gitRepository = gitRepositoryRepository
                .findFirstByProject_IdOrderBySortOrderAscIdAsc(inquiry.getProject().getId())
                .orElseThrow(DataNotFoundException::new);

        AgentProcessor agentProcessor = agentProcessorRegistry.processor(userSetting.getAgentType());

        // 암호화된 토큰은 호출 직전에만 복호화한다.
        String accessToken = agentTokenEncryptor.decrypt(agentAccount.getAccessToken());
        List<InquiryCategory> categories = inquiryCategoryRepository.findByUseYnTrueOrderBySortOrderAscIdAsc();
        String categoryContext = null;

        // 선택할 분류가 있으면 프로젝트 공통 세션에서 먼저 판정한다.
        if (!categories.isEmpty()) {
            AnalysisRun categoryRun = analysisPersistenceService.beginCategory(inquiryId, agentAccount,
                    userDetails.getId(), userSetting.getModel(), userSetting.getReasoningEffort());

            try {
                List<AgentCategoryDto> options = categories.stream().map(category -> AgentCategoryDto.builder()
                        .id(category.getId())
                        .categoryCode(category.getCategoryCode())
                        .categoryName(category.getCategoryName())
                        .description(category.getDescription())
                        .level(category.getLevel())
                        .parentInquiryCategoryId(category.getParentInquiryCategory() == null
                                ? null : category.getParentInquiryCategory().getId())
                        .build()).toList();
                AgentResponse<Long> categoryResult = agentProcessor.inquiryCategoryAnalysis(accessToken,
                        inquiry.getProject().getId(), categoryRun.getExternalSessionId(), gitRepository.getLocalPath(), options,
                        inquiry.getTitle(), inquiry.getContent(), null);

                // 목록 밖의 ID는 저장 단계에서 거부한다.
                analysisPersistenceService.completeCategory(inquiryId, categoryRun, categoryResult,
                        categories.stream().map(InquiryCategory::getId).toList());
                categoryContext = categories.stream()
                        .filter(category -> category.getId().equals(categoryResult.getData()))
                        .findFirst()
                        .map(category -> "선택된 카테고리: " + category.getCategoryName())
                        .orElse(null);
            } catch (RuntimeException exception) {
                analysisPersistenceService.fail(categoryRun, "카테고리 분석 실패");
                throw exception;
            }
        }

        // 첫 작업 차수와 문의 작업 세션을 연결해 동일 대화로 분석한다.
        AnalysisRun inquiryRun = analysisPersistenceService.beginInquiry(inquiryId, agentAccount,
                userDetails.getId(), userSetting.getModel(), userSetting.getReasoningEffort());

        try {
            AgentResponse<InquiryAnalysisResponse> analysisResult = agentProcessor.inquiryAnalysis(
                    accessToken, inquiryId, inquiryRun.getExternalSessionId(), gitRepository.getLocalPath(),
                    inquiry.getTitle(), inquiry.getContent(), categoryContext);
            
            analysisPersistenceService.completeInquiry(inquiryRun, analysisResult);
        } catch (RuntimeException exception) {
            analysisPersistenceService.fail(inquiryRun, "문의 분석 실패");
            throw exception;
        }
    }
}
