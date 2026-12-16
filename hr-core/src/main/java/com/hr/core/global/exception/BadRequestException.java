package com.hr.core.global.exception;

import com.hr.core.global.response.ResponseCode;

/**
 * 요청 값이나 참조 관계가 올바르지 않을 때 사용한다.
 */
public class BadRequestException extends BusinessException {
    /**
     * 요청 오류 예외 생성
     */
    public BadRequestException() {
        super(ResponseCode.BAD_REQUEST);
    }

    /**
     * 요청 오류 예외 생성
     */
    public BadRequestException(String message) {
        super(ResponseCode.BAD_REQUEST, message);
    }
}
