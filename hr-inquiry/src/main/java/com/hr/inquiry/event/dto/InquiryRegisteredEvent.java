package com.hr.inquiry.event.dto;

/**
 * 문의 저장 완료 뒤 AI 최초 분석 요청에 사용하는 식별자 이벤트다.
 */
public record InquiryRegisteredEvent(Long inquiryId) {
}
