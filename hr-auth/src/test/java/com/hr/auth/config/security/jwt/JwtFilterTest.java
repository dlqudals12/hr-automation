package com.hr.auth.config.security.jwt;

import com.hr.auth.global.properties.JwtProperties;
import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.global.exception.UnauthorizedException;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * JWT 필터가 인증 성공과 실패를 구분하는지 확인한다.
 */
class JwtFilterTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    /**
     * 잘못된 Access 쿠키 거부
     */
    @Test
    void invalidAccessCookieDelegatesUnauthorized() throws Exception {
        HandlerExceptionResolver exceptionResolver = mock(HandlerExceptionResolver.class);
        JwtFilter jwtFilter = new JwtFilter(new JwtProvider(properties()), exceptionResolver);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/users");
        request.setCookies(new Cookie(JwtTokenType.ACCESS.getCookieName(), "invalid-token"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        jwtFilter.doFilter(request, response, chain);

        verify(exceptionResolver).resolveException(eq(request), eq(response), isNull(),
                isA(UnauthorizedException.class));
        assertNull(chain.getRequest());
    }

    /**
     * 유효한 Access 쿠키 인증
     */
    @Test
    void validAccessCookieSetsAuthentication() throws Exception {
        JwtProperties properties = properties();
        JwtProvider provider = new JwtProvider(properties);
        JwtFilter jwtFilter = new JwtFilter(provider, mock(HandlerExceptionResolver.class));
        User user = User.builder().teamId(1L).loginId("tester").userName("테스터")
                .roleType(Role.USER).build();
        ReflectionTestUtils.setField(user, "id", 1L);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/users");
        request.setCookies(new Cookie(JwtTokenType.ACCESS.getCookieName(),
                provider.generate(user, JwtTokenType.ACCESS).token()));
        MockHttpServletResponse response = new MockHttpServletResponse();

        jwtFilter.doFilter(request, response, new MockFilterChain());

        assertEquals("tester", SecurityContextHolder.getContext().getAuthentication().getName());
        CustomUserDetails details = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getDetails();
        assertEquals(1L, details.getId());
        assertEquals("테스터", details.getUserName());
        assertEquals(Role.USER, details.getRoleType());
        assertEquals(200, response.getStatus());
    }

    /**
     * 테스트용 JWT 설정
     */
    private JwtProperties properties() {
        JwtProperties properties = new JwtProperties();
        properties.setSecretBase64(Base64.getEncoder().encodeToString(new byte[32]));
        properties.setAccessMinutes(1);
        properties.setRefreshMinutes(60);
        return properties;
    }
}
