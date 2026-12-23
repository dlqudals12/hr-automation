package com.hr.ai.event;

import com.hr.ai.domain.analysis.service.AnalysisExecutorService;
import com.hr.ai.domain.analysis.service.AnalysisPersistenceService;
import com.hr.ai.domain.session.service.AgentChatWorker;
import com.hr.core.global.contract.SsePublisher;
import com.hr.core.global.sse.SseEventType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Map;

/**
 * DB 등록이 커밋된 대화와 현재 차수 재분석을 비동기로 실행한다.
 */
@Component
@Slf4j
public class AgentSessionRequestedListener {

    private final TaskExecutor aiTaskExecutor;
    private final AgentChatWorker agentChatWorker;
    private final AnalysisExecutorService analysisExecutorService;
    private final AnalysisPersistenceService analysisPersistenceService;
    private final SsePublisher ssePublisher;

    /**
     * 세션 이벤트 리스너 생성
     */
    public AgentSessionRequestedListener(@Qualifier("aiTaskExecutor") TaskExecutor aiTaskExecutor,
                                         AgentChatWorker agentChatWorker,
                                         AnalysisExecutorService analysisExecutorService,
                                         AnalysisPersistenceService analysisPersistenceService, SsePublisher ssePublisher) {
        this.aiTaskExecutor = aiTaskExecutor;
        this.agentChatWorker = agentChatWorker;
        this.analysisExecutorService = analysisExecutorService;
        this.analysisPersistenceService = analysisPersistenceService;
        this.ssePublisher = ssePublisher;
    }

    /**
     * 저장된 대화 실행 접수
     */
    @TransactionalEventListener
    public void onChatRequested(AgentChatRequestedEvent event) {
        try {
            // 트랜잭션이 끝난 뒤 저장된 질문 ID만 실행기에 넘긴다.
            aiTaskExecutor.execute(() -> agentChatWorker.run(event.questionMessageId()));
        } catch (TaskRejectedException exception) {
            log.warn("대화 실행 대기열 초과: questionId={}", event.questionMessageId(), exception);
            agentChatWorker.fail(event.questionMessageId());
        }
    }

    /**
     * 저장된 재분석 실행 접수
     */
    @TransactionalEventListener
    public void onReanalysisRequested(InquiryReanalysisRequestedEvent event) {
        try {
            aiTaskExecutor.execute(() -> reanalyze(event));
        } catch (TaskRejectedException exception) {
            // 대기열에 넣지 못한 차수가 분석 중에 머무르지 않도록 한다.
            analysisPersistenceService.failReanalysis(event.processorId(), event.executionId(), "AI 실행 대기열이 가득 찼습니다.");
            publishReanalysisFailure(event);
        }
    }

    /**
     * 비동기 재분석 및 실패 통지
     */
    private void reanalyze(InquiryReanalysisRequestedEvent event) {
        try {
            analysisExecutorService.reanalyze(event.processorId(), event.executionId(), event.additionalInstructions());
        } catch (RuntimeException exception) {
            log.error("문의 재분석 실패: processorId={}", event.processorId(), exception);
            publishReanalysisFailure(event);
        }
    }

    /**
     * 재분석 실패 SSE 통지
     */
    private void publishReanalysisFailure(InquiryReanalysisRequestedEvent event) {
        ssePublisher.publish(event.loginId(), SseEventType.INQUIRY_REANALYSIS_FINISHED, null, Map.of(
                "inquiryId", event.inquiryId().toString(), "processorId", event.processorId().toString(), "status", "FAILED"));
    }
}
