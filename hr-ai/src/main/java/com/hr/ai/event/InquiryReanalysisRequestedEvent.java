package com.hr.ai.event;

/**
 * 기존 차수에 커밋된 재분석 실행 요청이다.
 */
public record InquiryReanalysisRequestedEvent(Long inquiryId, Long processorId, Long executionId,
                                              String additionalInstructions, String loginId) {
}
