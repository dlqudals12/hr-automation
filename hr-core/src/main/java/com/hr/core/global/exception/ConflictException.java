package com.hr.core.global.exception;

import com.hr.core.global.response.ResponseCode;

/**
 * 현재 업무 상태와 요청한 변경이 충돌할 때 사용한다.
 */
public class ConflictException extends BusinessException {
    /**
     * 상태 충돌 예외 생성
     */
    public ConflictException() {
        super(ResponseCode.CONFLICT);
    }

    /**
     * 상태 충돌 예외 생성
     */
    public ConflictException(String message) {
        super(ResponseCode.CONFLICT, message);
    }
}
