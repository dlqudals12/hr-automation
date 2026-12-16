package com.hr.core.global.exception;

import com.hr.core.global.response.ResponseCode;
import lombok.Getter;

/**
 * 예상 가능한 업무 오류의 응답 코드와 안내 문구를 보관한다.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ResponseCode responseCode;

    /**
     * 업무 예외 생성
     */
    public BusinessException(ResponseCode responseCode) {
        this(responseCode, responseCode.getMessage());
    }

    /**
     * 업무 예외 생성
     */
    public BusinessException(ResponseCode responseCode, String message) {
        super(message);
        this.responseCode = responseCode;
    }
}
