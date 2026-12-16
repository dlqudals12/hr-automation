package com.hr.core.global.exception;

import com.hr.core.global.response.ResponseCode;

/**
 * 요청한 업무 데이터를 찾을 수 없을 때 사용한다.
 */
public class DataNotFoundException extends BusinessException {
    /**
     * 데이터 없음 예외 생성
     */
    public DataNotFoundException() {
        super(ResponseCode.DATA_NOT_FOUND);
    }

    /**
     * 데이터 없음 예외 생성
     */
    public DataNotFoundException(String message) {
        super(ResponseCode.DATA_NOT_FOUND, message);
    }
}
