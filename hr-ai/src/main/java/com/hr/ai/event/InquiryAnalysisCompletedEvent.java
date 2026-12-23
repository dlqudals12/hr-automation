package com.hr.ai.event;

/**
 * 문의 담당자에게 전달할 분석 완료 정보다.
 */
public record InquiryAnalysisCompletedEvent(String loginId, Long inquiryId, Long processorId,
                                            Long executionId, String title) {
}
