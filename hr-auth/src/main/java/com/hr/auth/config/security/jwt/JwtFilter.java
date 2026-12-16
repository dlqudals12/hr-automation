package com.hr.auth.config.security.jwt;

import com.hr.core.global.exception.UnauthorizedException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

/**
 * Access 쿠키를 검증하고 요청의 인증 정보를 설정한다.
 */
@Component
@Slf4j
public class JwtFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final HandlerExceptionResolver exceptionResolver;

    public JwtFilter(JwtProvider jwtProvider,
                     @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.jwtProvider = jwtProvider;
        this.exceptionResolver = exceptionResolver;
    }

    /**
     * Access 토큰 인증
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        // 브라우저는 Access 쿠키를 사용하고 Swagger의 Bearer 입력도 허용한다.
        String token = jwtProvider.getToken(request, JwtTokenType.ACCESS);

        if (!StringUtils.hasText(token)) {
            String authorization = request.getHeader("Authorization");

            if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
                token = authorization.substring(7);
            }
        }

        if (StringUtils.hasText(token)) {
            try {
                // 서명·만료·용도를 확인한 뒤 현재 요청에 인증을 설정한다.
                SecurityContextHolder.getContext().setAuthentication(jwtProvider.authentication(token));
            } catch (RuntimeException exception) {
                // 잘못된 토큰은 공통 예외 처리기로 보내고 원문은 기록하지 않는다.
                SecurityContextHolder.clearContext();
                log.warn("Access JWT 인증 실패: method={}, path={}, cause={}", request.getMethod(),
                        request.getRequestURI(), exception.getClass().getSimpleName());
                exceptionResolver.resolveException(request, response, null, new UnauthorizedException());
                return;
            }
        }

        chain.doFilter(request, response);
    }

    /**
     * 인증 API의 Access 검사 제외
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 만료된 Access 쿠키가 로그인·갱신·로그아웃을 막지 않게 한다.
        String path = request.getRequestURI();
        return path.equals("/api/v1/auth/login")
                || path.equals("/api/v1/auth/refresh")
                || path.equals("/api/v1/auth/logout");
    }
}
