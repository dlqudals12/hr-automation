package com.hr.auth.config.security.jwt;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * JWT 용도와 쿠키 이름을 구분한다.
 */
@Getter
@RequiredArgsConstructor
public enum JwtTokenType {
    ACCESS("access-token"),
    REFRESH("refresh-token");

    private final String cookieName;
}
