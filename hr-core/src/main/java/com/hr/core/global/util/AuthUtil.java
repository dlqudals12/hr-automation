package com.hr.core.global.util;

import com.hr.core.data.dto.CustomUserDetails;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 현재 요청의 인증 정보를 공통 감사 필드에서 사용할 수 있게 제공한다.
 */
public final class AuthUtil {

    /**
     * 인증 도구 생성
     */
    private AuthUtil() {
    }

    /**
     * 현재 로그인 ID 조회
     */
    public static CustomUserDetails auth() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getDetails() instanceof CustomUserDetails user)) {
            throw new AuthenticationCredentialsNotFoundException("인증된 사용자를 찾을 수 없습니다.");
        }

        return user;
    }
}
