package com.hr.auth.config.security.jwt;

import com.hr.auth.data.repository.user.UserRepository;
import com.hr.auth.domain.user.dto.request.LoginRequest;
import com.hr.auth.domain.user.service.AuthService;
import com.hr.auth.global.properties.JwtProperties;
import com.hr.auth.global.util.CookieUtils;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.global.exception.UnauthorizedException;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Access·Refresh 쿠키 발급과 용도 분리를 확인한다.
 */
class JwtProviderTest {

    /**
     * 로그인·갱신·로그아웃 쿠키 확인
     */
    @Test
    void cookieAuthenticationFlow() {
        // 테스트 전용 서명 키와 실제 BCrypt 해시를 사용한다.
        JwtProperties properties = new JwtProperties();
        properties.setSecretBase64(Base64.getEncoder().encodeToString(new byte[32]));
        properties.setAccessMinutes(1);
        properties.setRefreshMinutes(60);
        JwtProvider jwtProvider = new JwtProvider(properties);
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        User user = User.builder().teamId(1L).loginId("tester")
                .password(passwordEncoder.encode("correct-password"))
                .userName("테스터").email("tester@example.local").roleType(Role.USER).build();
        ReflectionTestUtils.setField(user, "id", 1L);
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByLoginId("tester")).thenReturn(Optional.of(user));
        AuthService authService = new AuthService(userRepository, passwordEncoder, jwtProvider);
        LoginRequest loginRequest = new LoginRequest();
        ReflectionTestUtils.setField(loginRequest, "loginId", "tester");
        ReflectionTestUtils.setField(loginRequest, "password", "correct-password");

        // 로그인 응답은 토큰 없이 사용자만 반환하고 두 HttpOnly 쿠키를 발급한다.
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertEquals("tester", authService.login(loginRequest, request, response).getUser().getLoginId());
        assertEquals(2, response.getHeaders("Set-Cookie").size());
        assertTrue(response.getHeaders("Set-Cookie").stream().allMatch(cookie -> cookie.contains("HttpOnly")));

        // Refresh 토큰은 Access 인증에 사용할 수 없다.
        String refreshToken = jwtProvider.generate(user, JwtTokenType.REFRESH).token();
        assertThrows(RuntimeException.class, () -> jwtProvider.authentication(refreshToken));
        MockHttpServletRequest refreshRequest = new MockHttpServletRequest();
        refreshRequest.setCookies(new Cookie(JwtTokenType.REFRESH.getCookieName(), refreshToken));
        MockHttpServletResponse refreshResponse = new MockHttpServletResponse();
        authService.refresh(refreshRequest, refreshResponse);
        assertEquals(2, refreshResponse.getHeaders("Set-Cookie").size());

        // 로그아웃은 두 쿠키를 만료시킨다.
        MockHttpServletResponse logoutResponse = new MockHttpServletResponse();
        CookieUtils.deleteTokenCookies(request, logoutResponse);
        assertTrue(logoutResponse.getHeaders("Set-Cookie").stream().allMatch(cookie -> cookie.contains("Max-Age=0")));
    }

    /**
     * 잘못된 비밀번호 거부 확인
     */
    @Test
    void invalidPasswordDoesNotIssueCookies() {
        JwtProperties properties = new JwtProperties();
        properties.setSecretBase64(Base64.getEncoder().encodeToString(new byte[32]));
        JwtProvider jwtProvider = new JwtProvider(properties);
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByLoginId("tester")).thenReturn(Optional.of(
                User.builder().teamId(1L).loginId("tester").password(new BCryptPasswordEncoder().encode("correct"))
                        .roleType(Role.USER).build()));
        AuthService authService = new AuthService(userRepository, new BCryptPasswordEncoder(), jwtProvider);
        LoginRequest loginRequest = new LoginRequest();
        ReflectionTestUtils.setField(loginRequest, "loginId", "tester");
        ReflectionTestUtils.setField(loginRequest, "password", "incorrect");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThrows(UnauthorizedException.class,
                () -> authService.login(loginRequest, new MockHttpServletRequest(), response));
        assertFalse(response.containsHeader("Set-Cookie"));
    }
}
