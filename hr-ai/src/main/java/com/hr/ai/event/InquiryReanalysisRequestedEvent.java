package com.hr.ai.event;

/**
 * 커밋된 다음 차수의 재분석 요청이다.
 */
public record InquiryReanalysisRequestedEvent(Long inquiryId, Long processorId, String question, String loginId) {
}
