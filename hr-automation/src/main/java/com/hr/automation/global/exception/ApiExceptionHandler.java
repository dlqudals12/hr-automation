package com.hr.automation.global.exception;

import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.response.CommonResponse;
import com.hr.core.global.response.ResponseCode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 업무 오류와 DB 제약 오류를 공통 API 응답으로 변환한다.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * 업무 오류의 상태와 안내 문구를 응답한다.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<CommonResponse> business(BusinessException exception) {
        ResponseCode code = exception.getResponseCode();

        return ResponseEntity.status(code.getStatus())
                .body(new CommonResponse(code.getStatus(), code.name(), exception.getMessage()));
    }

    /**
     * DB 제약의 내부 SQL을 노출하지 않고 충돌을 알린다.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<CommonResponse> duplicate(DataIntegrityViolationException exception) {
        ResponseCode code = ResponseCode.CONFLICT;

        return ResponseEntity.status(code.getStatus())
                .body(new CommonResponse(code.getStatus(), code.name(), code.getMessage()));
    }

    /**
     * DTO 입력 검증 오류를 같은 응답 형식으로 알린다.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonResponse> invalid(MethodArgumentNotValidException exception) {
        ResponseCode code = ResponseCode.BAD_REQUEST;

        return ResponseEntity.status(code.getStatus())
                .body(new CommonResponse(code.getStatus(), code.name(), code.getMessage()));
    }
}
