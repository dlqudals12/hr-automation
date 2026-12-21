package com.hr.automation.global.exception;

import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.exception.ForbiddenException;
import com.hr.core.global.exception.UnauthorizedException;
import com.hr.core.global.response.CommonResponse;
import com.hr.core.global.response.ResponseCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 업무 오류와 DB 제약 오류를 공통 API 응답으로 변환한다.
 */
@RestControllerAdvice
@Slf4j
public class ApiExceptionHandler {

    /**
     * 첨부 요청 크기 초과 응답
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<CommonResponse> uploadSize(MaxUploadSizeExceededException exception) {
        // 파일 제한에 걸린 요청은 크기 초과 상태로 돌려준다.
        ResponseCode code = ResponseCode.FILE_TOO_LARGE;
        return ResponseEntity.status(code.getStatus())
                .body(new CommonResponse(code.getStatus(), code.name(), code.getMessage()));
    }

    /**
     * 인증 실패 응답
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<CommonResponse> authentication(AuthenticationException exception,
                                                         HttpServletRequest request) {
        // MVC 안에서 발생한 인증 오류도 업무 오류 형식으로 응답한다.
        return business(new UnauthorizedException(), request);
    }

    /**
     * 역할 권한 실패 응답
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<CommonResponse> accessDenied(AccessDeniedException exception,
                                                       HttpServletRequest request) {
        // Controller의 @Secured 거부도 403으로 응답한다.
        return business(new ForbiddenException(), request);
    }

    /**
     * 업무 예외 응답
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<CommonResponse> business(BusinessException exception, HttpServletRequest request) {
        ResponseCode code = exception.getResponseCode();

        // 클라이언트에는 기존 업무 코드를 전달하고 서버에는 실패 지점을 남긴다.
        log.warn("업무 요청 실패\n  method: {}\n  path: {}\n  code: {}\n  message: {}", request.getMethod(),
                request.getRequestURI(), code.name(), exception.getMessage(), exception);

        return ResponseEntity.status(code.getStatus())
                .body(new CommonResponse(code.getStatus(), code.name(), exception.getMessage()));
    }

    /**
     * 중복 예외 응답
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<CommonResponse> duplicate(DataIntegrityViolationException exception,
                                                    HttpServletRequest request) {
        ResponseCode code = ResponseCode.CONFLICT;

        // DB 제약 실패는 실제 원인을 추적할 수 있도록 서버에 기록한다.
        log.error("DB 제약 오류: method={}, path={}", request.getMethod(), request.getRequestURI(), exception);

        return ResponseEntity.status(code.getStatus())
                .body(new CommonResponse(code.getStatus(), code.name(), code.getMessage()));
    }

    /**
     * 입력 검증 예외 응답
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonResponse> invalid(MethodArgumentNotValidException exception,
                                                  HttpServletRequest request) {
        ResponseCode code = ResponseCode.BAD_REQUEST;

        // 요청 필드 검증 실패는 인증정보 없이 경로와 필드명만 남긴다.
        log.warn("요청값 검증 실패: method={}, path={}, field={}", request.getMethod(),
                request.getRequestURI(), exception.getBindingResult().getFieldErrors().stream()
                        .map(FieldError::getField).distinct().toList());

        return ResponseEntity.status(code.getStatus())
                .body(new CommonResponse(code.getStatus(), code.name(), code.getMessage()));
    }

    /**
     * 예상하지 못한 예외 응답
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResponse> unexpected(Exception exception, HttpServletRequest request) {
        // 예상하지 못한 오류는 스택을 남기고 응답에는 내부 정보를 숨긴다.
        log.error("요청 처리 오류: method={}, path={}", request.getMethod(), request.getRequestURI(), exception);
        ResponseCode code = ResponseCode.INTERNAL_SERVER_ERROR;

        return ResponseEntity.status(code.getStatus())
                .body(new CommonResponse(code.getStatus(), code.name(), code.getMessage()));
    }
}
