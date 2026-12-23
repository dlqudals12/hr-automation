package com.hr.ai.event;

import com.hr.core.global.contract.SsePublisher;
import com.hr.core.global.sse.SseEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Map;

/**
 * 분석 결과가 커밋되면 문의 담당자에게 완료 알림을 보낸다.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class InquiryAnalysisCompletedListener {

    private final SsePublisher ssePublisher;

    /**
     * 문의 분석 완료 통지
     */
    @TransactionalEventListener
    public void onCompleted(InquiryAnalysisCompletedEvent event) {
        // 공통 문의 상세에서 분석이 완료된 차수로 이동한다.
        String uri = "/inquiries/detail/" + event.inquiryId() + "?tab=analysis&processorId=" + event.processorId();

        try {
            // 현재 담당자의 SSE 연결에만 결과 링크를 전달한다.
            ssePublisher.publish(event.loginId(), SseEventType.INQUIRY_ANALYSIS_COMPLETED, uri, Map.of(
                    "inquiryId", event.inquiryId().toString(), "processorId", event.processorId().toString(),
                    "executionId", event.executionId().toString(), "title", event.title()));
        } catch (RuntimeException exception) {
            // 알림 전송 오류가 이미 커밋된 분석을 실패로 바꾸지 않게 한다.
            log.warn("문의 분석 완료 알림 전송 실패: processorId={}", event.processorId(), exception);
        }
    }
}
