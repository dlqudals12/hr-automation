package com.hr.core.global.exception;

import com.hr.core.global.response.ResponseCode;

/**
 * 필요한 서비스 설정이나 내부 실행 수단이 준비되지 않았을 때 사용한다.
 */
public class ServiceUnavailableException extends BusinessException {
    /**
     * 서비스 준비 오류 예외 생성
     */
    public ServiceUnavailableException() {
        super(ResponseCode.SERVICE_UNAVAILABLE);
    }

    /**
     * 서비스 준비 오류 예외 생성
     */
    public ServiceUnavailableException(String message) {
        super(ResponseCode.SERVICE_UNAVAILABLE, message);
    }
}
