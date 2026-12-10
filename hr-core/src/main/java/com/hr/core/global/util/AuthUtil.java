package com.hr.core.global.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 현재 요청의 인증 정보를 공통 감사 필드에서 사용할 수 있게 제공한다.
 */
public final class AuthUtil {

    private AuthUtil() {
    }

    /**
     * 로그인 ID를 반환하며, 로컬 초기화처럼 요청 밖에서 실행할 때는 system을 반환한다.
     */
    public static String currentLoginId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return "system";
        }

        return authentication.getName();
    }
}
