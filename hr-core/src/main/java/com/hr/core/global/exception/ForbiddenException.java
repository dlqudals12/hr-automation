package com.hr.core.global.exception;

import com.hr.core.global.response.ResponseCode;

/**
 * 인증된 사용자가 대상 업무에 접근할 수 없을 때 사용한다.
 */
public class ForbiddenException extends BusinessException {
    /**
     * 접근 거부 예외 생성
     */
    public ForbiddenException() {
        super(ResponseCode.FORBIDDEN);
    }

    /**
     * 접근 거부 예외 생성
     */
    public ForbiddenException(String message) {
        super(ResponseCode.FORBIDDEN, message);
    }
}
