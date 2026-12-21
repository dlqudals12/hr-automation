package com.hr.core.global.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * API 성공·실패 응답에 공통으로 사용하는 코드다.
 */
@Getter
@RequiredArgsConstructor
public enum ResponseCode {
    OK(200, "성공"),
    BAD_REQUEST(400, "요청 값을 확인해 주세요."),
    UNAUTHORIZED(401, "인증이 필요합니다."),
    FORBIDDEN(403, "접근 권한이 없습니다."),
    DATA_NOT_FOUND(404, "요청한 데이터를 찾을 수 없습니다."),
    DUPLICATED(409, "중복된 데이터 입니다"),
    CONFLICT(409, "충돌이 일어나는 데이터 입니다."),
    FILE_TOO_LARGE(413, "첨부를 포함한 요청 크기는 최대 20MB입니다."),
    ANALYSIS_FAILED(502, "AI 분석 결과를 처리할 수 없습니다."),
    SERVICE_UNAVAILABLE(503, "서비스를 사용할 수 없습니다."),
    INTERNAL_SERVER_ERROR(500, "요청 처리 중 오류가 발생했습니다.");

    private final int status;
    private final String message;
}
