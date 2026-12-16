package com.hr.auth.global.util;

import com.hr.auth.config.security.jwt.JwtProvider;
import com.hr.auth.config.security.jwt.JwtTokenType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

/**
 * Access·Refresh 토큰 쿠키를 발급하고 삭제한다.
 */
public final class CookieUtils {

    private CookieUtils() {
    }

    /**
     * JWT 쿠키 발급
     */
    public static void createTokenCookies(JwtProvider.JwtTokenDto tokenDto,
                                          HttpServletRequest request, HttpServletResponse response) {
        // 토큰 만료 시간과 쿠키 만료 시간을 일치시킨다.
        response.addHeader("Set-Cookie", cookie(tokenDto.tokenType(), tokenDto.token(),
                Duration.ofSeconds(tokenDto.expire()), request.isSecure()));
    }

    /**
     * JWT 쿠키 삭제
     */
    public static void deleteTokenCookies(HttpServletRequest request, HttpServletResponse response) {
        // 로그인 시 사용한 경로에서 두 쿠키를 함께 만료시킨다.
        response.addHeader("Set-Cookie", cookie(JwtTokenType.ACCESS, "", Duration.ZERO, request.isSecure()));
        response.addHeader("Set-Cookie", cookie(JwtTokenType.REFRESH, "", Duration.ZERO, request.isSecure()));
    }

    /**
     * 쿠키 속성 구성
     */
    private static String cookie(JwtTokenType tokenType, String value, Duration maxAge, boolean secure) {
        return ResponseCookie.from(tokenType.getCookieName(), value)
                .path("/")
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .maxAge(maxAge)
                .build()
                .toString();
    }
}
