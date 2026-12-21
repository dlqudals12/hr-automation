package com.hr.ai.domain.analysis.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hr.ai.domain.agentaccount.dto.response.AgentResponse;
import com.hr.ai.domain.agentaccount.dto.response.InquiryAnalysisResponse;
import com.hr.ai.domain.analysis.dto.AnalysisRun;
import com.hr.core.data.model.entity.agent.*;
import com.hr.core.data.model.entity.inquiry.*;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.repository.agent.AgentExecutionRepository;
import com.hr.core.data.repository.agent.AgentSessionMessageRepository;
import com.hr.core.data.repository.agent.AgentSessionRepository;
import com.hr.core.data.repository.inquiry.InquiryCategoryRepository;
import com.hr.core.data.repository.inquiry.InquiryRepository;
import com.hr.core.data.repository.processor.InquiryProcessorRepository;
import com.hr.core.data.repository.processor.InquiryProcessorTaskRepository;
import com.hr.core.data.repository.user.UserRepository;
import com.hr.core.global.exception.AnalysisException;
import com.hr.core.global.exception.DataNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 외부 Agent 호출 전후의 세션·실행·보고서 저장 경계를 관리한다.
 */
@Service
@RequiredArgsConstructor
public class AnalysisPersistenceService {

    private final AgentSessionRepository agentSessionRepository;
    private final AgentExecutionRepository agentExecutionRepository;
    private final AgentSessionMessageRepository agentSessionMessageRepository;
    private final InquiryRepository inquiryRepository;
    private final InquiryCategoryRepository inquiryCategoryRepository;
    private final InquiryProcessorRepository inquiryProcessorRepository;
    private final InquiryProcessorTaskRepository inquiryProcessorTaskRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    /**
     * 최초 분석 차수 접수
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Long requestInquiry(Long inquiryId, Long userId) {
        // 동일 문의의 등록 이벤트가 같은 차수를 동시에 분석하지 않도록 잠근다.
        Inquiry inquiry = inquiryRepository.findLockedById(inquiryId).orElseThrow(DataNotFoundException::new);
        InquiryProcessor processor = inquiryProcessorRepository.findFirstByInquiry_IdOrderByWorkNoDesc(inquiryId)
                .orElse(null);

        if (processor != null) {
            if (processor.getStatus() != ProcessorStatus.FAILED || processor.getAnalysisFailureReason() == null) {
                return null;
            }

            processor.restartAnalysis();
            return processor.getId();
        }

        // 외부 연동 설정을 조회하기 전에 차수를 확정한다.
        User user = userRepository.findById(userId).orElseThrow(DataNotFoundException::new);
        return inquiryProcessorRepository.save(InquiryProcessor.builder()
                .inquiry(inquiry)
                .user(user)
                .workNo(1)
                .build()).getId();
    }

    /**
     * 프로젝트 카테고리 분석 시작
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AnalysisRun beginCategory(Long inquiryId, AgentAccount account, Long userId,
                                     String model, String reasoningEffort) {
        // 프로젝트별 공통 세션을 찾기 위해 문의의 프로젝트를 확인한다.
        Inquiry inquiry = inquiryRepository.findById(inquiryId).orElseThrow(DataNotFoundException::new);
        User user = userRepository.findById(userId).orElseThrow(DataNotFoundException::new);
        Long projectId = inquiry.getProject().getId();

        // 같은 Agent 유형의 프로젝트 세션이 없으면 빈 세션을 만든다.
        AgentSession session = agentSessionRepository
                .findFirstByProject_IdAndSessionTypeAndAgentTypeAndUseYnTrueOrderByIdDesc(
                        projectId, AgentSessionType.PROJECT_CATEGORY_ANALYSIS, account.getAgentType())
                .orElseGet(() -> agentSessionRepository
                        .findFirstByProject_IdAndSessionTypeAndAgentTypeIsNullAndUseYnTrueOrderByIdDesc(
                                projectId, AgentSessionType.PROJECT_CATEGORY_ANALYSIS)
                        .orElseGet(() -> agentSessionRepository.save(AgentSession.builder()
                                .project(inquiry.getProject())
                                .agentType(account.getAgentType())
                                .title("프로젝트 카테고리 분석")
                                .sessionType(AgentSessionType.PROJECT_CATEGORY_ANALYSIS)
                                .build())));

        // Clone 시 만든 빈 세션은 첫 분석에서 실제 Agent 유형과 연결한다.
        if (session.getAgentType() == null) {
            session.assignAgentType(account.getAgentType());
        }

        // 분류 분석도 실행 이력으로 남긴다.
        AgentExecution execution = agentExecutionRepository.save(AgentExecution.builder()
                .agentSession(session)
                .agentAccount(account)
                .user(user)
                .executionType("ANALYSIS")
                .model(model)
                .reasoningEffort(reasoningEffort)
                .build());

        return AnalysisRun.builder()
                .sessionId(session.getId())
                .externalSessionId(session.getExternalSessionId())
                .executionId(execution.getId())
                .build();
    }

    /**
     * 카테고리 분석 완료
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeCategory(Long inquiryId, AnalysisRun run, AgentResponse<Long> result,
                                 List<Long> availableCategoryIds) {
        // 응답이 제공된 분류 목록 밖을 가리키면 문의 분류를 변경하지 않는다.
        Long categoryId = result.getData();

        if (categoryId != null && !availableCategoryIds.contains(categoryId)) {
            throw new AnalysisException("AI 카테고리 판정 결과가 목록에 없음");
        }

        AgentSession session = agentSessionRepository.findById(run.getSessionId())
                .orElseThrow(DataNotFoundException::new);
        AgentExecution execution = agentExecutionRepository.findById(run.getExecutionId())
                .orElseThrow(DataNotFoundException::new);
        Inquiry inquiry = inquiryRepository.findById(inquiryId).orElseThrow(DataNotFoundException::new);

        // 선택 결과가 있으면 실제 카테고리 Entity로 문의에 연결한다.
        if (categoryId != null) {
            InquiryCategory category = inquiryCategoryRepository.findById(categoryId)
                    .orElseThrow(DataNotFoundException::new);
            inquiry.classify(category);
        }

        LocalDateTime completedAt = LocalDateTime.now();
        session.connect(result.getSessionId(), completedAt);
        execution.complete(result.getInputTokens(), result.getCachedInputTokens(), result.getOutputTokens());
        agentSessionMessageRepository.save(AgentSessionMessage.builder()
                .agentSession(session)
                .agentExecution(execution)
                .content(categoryId == null ? "카테고리 미분류" : "카테고리 ID: " + categoryId)
                .structuredData("{\"categoryId\":" + categoryId + "}")
                .inputTokens(result.getInputTokens())
                .cachedInputTokens(result.getCachedInputTokens())
                .outputTokens(result.getOutputTokens())
                .build());
    }

    /**
     * 문의 최초 분석 시작
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AnalysisRun beginInquiry(Long processorId, AgentAccount account, String model, String reasoningEffort) {
        // 같은 문의의 작업 차수와 대화 세션을 이어서 사용한다.
        InquiryProcessor processor = inquiryProcessorRepository.findById(processorId)
                .orElseThrow(DataNotFoundException::new);
        Inquiry inquiry = processor.getInquiry();
        AgentSession session = inquiryProcessorRepository
                .findFirstByInquiry_IdAndAgentSession_SessionTypeAndAgentSession_UseYnTrueOrderByWorkNoDesc(
                        inquiry.getId(), AgentSessionType.INQUIRY_WORK)
                .map(InquiryProcessor::getAgentSession)
                .orElseGet(() -> agentSessionRepository.save(AgentSession.builder()
                        .project(inquiry.getProject())
                        .agentType(account.getAgentType())
                        .title(inquiry.getTitle())
                        .sessionType(AgentSessionType.INQUIRY_WORK)
                        .build()));

        // 분류된 문의의 카테고리를 작업 세션에도 기록한다.
        session.classify(inquiry.getInquiryCategory());

        // 실행을 저장하기 전에 차수와 작업 세션을 연결한다.
        processor.connectAgentSession(session);

        AgentExecution execution = agentExecutionRepository.save(AgentExecution.builder()
                .agentSession(session)
                .agentAccount(account)
                .inquiryProcessor(processor)
                .user(processor.getUser())
                .executionType("ANALYSIS")
                .model(model)
                .reasoningEffort(reasoningEffort)
                .build());

        return AnalysisRun.builder()
                .sessionId(session.getId())
                .externalSessionId(session.getExternalSessionId())
                .executionId(execution.getId())
                .build();
    }

    /**
     * AI 호출 시작 기록
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void start(AnalysisRun run) {
        // AI 호출 전에 실행 중 상태를 별도 커밋한다.
        AgentExecution execution = agentExecutionRepository.findById(run.getExecutionId())
                .orElseThrow(DataNotFoundException::new);
        execution.start();
    }

    /**
     * 문의 분석 보고서와 예상 작업 저장
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeInquiry(AnalysisRun run, AgentResponse<InquiryAnalysisResponse> result) {
        // AI 응답이 비어 있으면 작업 준비 상태로 바꾸지 않는다.
        InquiryAnalysisResponse analysis = result.getData();

        if (analysis == null || analysis.getReport() == null || analysis.getReport().isBlank()
                || analysis.getTasks() == null) {
            throw new AnalysisException("AI 문의 분석 결과가 비어 있음");
        }

        AgentSession session = agentSessionRepository.findById(run.getSessionId())
                .orElseThrow(DataNotFoundException::new);
        AgentExecution execution = agentExecutionRepository.findById(run.getExecutionId())
                .orElseThrow(DataNotFoundException::new);
        InquiryProcessor processor = execution.getInquiryProcessor();

        // 보고서 원문과 구조화 응답을 동일 실행의 메시지로 보존한다.
        try {
            agentSessionMessageRepository.save(AgentSessionMessage.builder()
                    .agentSession(session)
                    .agentExecution(execution)
                    .content(analysis.getReport())
                    .structuredData(objectMapper.writeValueAsString(analysis))
                    .inputTokens(result.getInputTokens())
                    .cachedInputTokens(result.getCachedInputTokens())
                    .outputTokens(result.getOutputTokens())
                    .build());
        } catch (JsonProcessingException exception) {
            AnalysisException failure = new AnalysisException("AI 분석 결과를 저장할 형식으로 변환하지 못함");
            failure.initCause(exception);
            throw failure;
        }

        // 빈 작업을 완료된 작업으로 만들지 않고 예상 작업만 생성한다.
        for (InquiryAnalysisResponse.TaskDto task : analysis.getTasks()) {

            if (task == null || task.getSortOrder() == null || task.getContent() == null
                    || task.getContent().isBlank()) {
                throw new AnalysisException("AI 예상 작업 형식 오류");
            }

            inquiryProcessorTaskRepository.save(InquiryProcessorTask.builder()
                    .inquiryProcessor(processor)
                    .content(task.getContent())
                    .sortOrder(task.getSortOrder())
                    .build());
        }

        // 저장이 모두 성공한 뒤에만 작업 차수를 실행 준비 상태로 변경한다.
        session.connect(result.getSessionId(), LocalDateTime.now());
        execution.complete(result.getInputTokens(), result.getCachedInputTokens(), result.getOutputTokens());
        processor.completeAnalysis();
    }

    /**
     * 분석 실패 기록
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(Long processorId, AnalysisRun run, String message) {
        // 설정 단계에서 실패해도 먼저 생성된 차수는 실패로 남긴다.
        InquiryProcessor processor = inquiryProcessorRepository.findById(processorId)
                .orElseThrow(DataNotFoundException::new);
        processor.failAnalysis(message);

        // 실제로 생성된 AI 실행이 있는 단계만 실행 이력도 갱신한다.
        if (run != null) {
            AgentExecution execution = agentExecutionRepository.findById(run.getExecutionId())
                    .orElseThrow(DataNotFoundException::new);
            execution.fail("ANALYSIS_FAILED", message);
        }
    }
}
