package com.hr.core.global.exception;

import com.hr.core.global.response.ResponseCode;

/**
 * 중복 등록이나 중복 코드 입력을 충돌 응답으로 전달한다.
 */
public class DuplicatedException extends BusinessException {

    /**
     * 중복 예외 생성
     */
    public DuplicatedException() {
        super(ResponseCode.DUPLICATED);
    }

    /**
     * 중복 예외 생성
     */
    public DuplicatedException(String message) {
        super(ResponseCode.DUPLICATED, message);
    }
}
