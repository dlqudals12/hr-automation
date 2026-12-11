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
    CONFLICT(409, "중복되거나 사용 중인 데이터입니다."),
    SERVICE_UNAVAILABLE(503, "서비스를 사용할 수 없습니다.");

    private final int status;
    private final String message;
}
