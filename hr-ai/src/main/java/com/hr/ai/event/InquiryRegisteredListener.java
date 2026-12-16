package com.hr.ai.event;

import com.hr.ai.domain.analysis.service.InitialAnalysisDispatchService;
import com.hr.core.global.event.InquiryRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 문의 등록 커밋 뒤 최초 분석 실행 계약에 이벤트를 전달한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InquiryRegisteredListener {
    private final InitialAnalysisDispatchService initialAnalysisDispatchService;

    /**
     * 문의 등록 이벤트 처리
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async("aiInquiryRegisteredListenerExecutor")
    public void onRegistered(InquiryRegisteredEvent event) {
        // 커밋된 문의의 최초 분석을 별도 스레드와 트랜잭션에서 접수한다.
        try {
            initialAnalysisDispatchService.enqueue(event.inquiryId());
        } catch (RuntimeException exception) {
            // 커밋된 등록 요청의 성공 여부와 AI 접수 실패를 혼동하지 않는다.
            log.error("AI 최초 분석 접수 실패: inquiryId={}", event.inquiryId(), exception);
        }
    }
}
