package com.hr.core.global.exception;

import com.hr.core.global.response.ResponseCode;

/**
 * 로그인 정보가 유효하지 않을 때 사용한다.
 */
public class UnauthorizedException extends BusinessException {
    /**
     * 인증 오류 예외 생성
     */
    public UnauthorizedException() {
        super(ResponseCode.UNAUTHORIZED);
    }

    /**
     * 인증 오류 예외 생성
     */
    public UnauthorizedException(String message) {
        super(ResponseCode.UNAUTHORIZED, message);
    }
}
