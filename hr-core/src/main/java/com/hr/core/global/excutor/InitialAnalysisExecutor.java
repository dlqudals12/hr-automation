package com.hr.core.global.excutor;

/**
 * 문의 등록 후 최초 분석 작업을 접수하는 모듈 간 계약이다.
 */
public interface InitialAnalysisExecutor {

    /**
     * 최초 분석 접수
     */
    void analyzeInquiry(Long inquiryId);
}
