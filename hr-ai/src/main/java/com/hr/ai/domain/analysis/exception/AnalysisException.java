package com.hr.ai.domain.analysis.exception;

import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.response.ResponseCode;

/**
 * AI 분석 결과를 처리할 수 없을 때 사용한다.
 */
public class AnalysisException extends BusinessException {

    /**
     * 분석 실패 예외 생성
     */
    public AnalysisException(String message) {
        super(ResponseCode.SERVICE_UNAVAILABLE, message);
    }
}
