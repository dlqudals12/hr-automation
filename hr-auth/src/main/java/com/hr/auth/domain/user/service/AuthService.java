package com.hr.auth.domain.user.service;

import com.hr.core.global.exception.UnauthorizedException;
import com.hr.auth.config.security.jwt.JwtProvider;
import com.hr.auth.config.security.jwt.JwtTokenType;
import com.hr.auth.global.util.CookieUtils;
import com.hr.core.data.repository.user.UserRepository;
import com.hr.auth.domain.user.dto.request.LoginRequest;
import com.hr.auth.domain.user.dto.response.LoginResponse;
import com.hr.auth.domain.user.dto.response.UserResponse;
import com.hr.core.data.model.entity.user.User;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 활성 사용자 자격 증명을 확인하고 로그인 토큰을 발급한다.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    /**
     * 로그인
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest,
                               HttpServletResponse httpResponse) {
        // 존재하지 않는 사용자와 틀린 비밀번호를 동일한 401로 처리한다.
        var user = userRepository.findByLoginId(request.getLoginId())
                .orElseThrow(UnauthorizedException::new);

        // 중지 계정과 비밀번호 오류에 같은 응답을 사용해 계정 상태를 노출하지 않는다.
        if (!user.getUseYn() || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException();
        }

        // Access·Refresh 토큰은 HttpOnly 쿠키로만 전달한다.
        issueCookies(user, httpRequest, httpResponse);
        return LoginResponse.builder().user(UserResponse.from(user)).build();
    }

    /**
     * JWT 갱신
     */
    @Transactional(readOnly = true)
    public void refresh(HttpServletRequest request, HttpServletResponse response) {
        // Refresh 쿠키가 없거나 유효하지 않으면 두 쿠키를 지운다.
        String token = jwtProvider.getToken(request, JwtTokenType.REFRESH);
        String loginId;

        try {
            loginId = jwtProvider.subject(token, JwtTokenType.REFRESH);
        } catch (RuntimeException exception) {
            CookieUtils.deleteTokenCookies(request, response);
            throw new UnauthorizedException();
        }

        // 중지 또는 삭제된 사용자는 새 토큰을 발급하지 않는다.
        var user = userRepository.findByLoginId(loginId).orElse(null);

        if (user == null || !user.getUseYn()) {
            CookieUtils.deleteTokenCookies(request, response);
            throw new UnauthorizedException();
        }

        issueCookies(user, request, response);
    }

    /**
     * 로그아웃
     */
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        // Redis를 사용하지 않으므로 브라우저 쿠키를 만료시킨다.
        CookieUtils.deleteTokenCookies(request, response);
    }

    /**
     * Access·Refresh 쿠키 발급
     */
    private void issueCookies(User user,
                              HttpServletRequest request, HttpServletResponse response) {
        // 두 토큰의 만료 시간을 구분해 새 쿠키를 발급한다.
        CookieUtils.createTokenCookies(jwtProvider.generate(user, JwtTokenType.ACCESS), request, response);
        CookieUtils.createTokenCookies(jwtProvider.generate(user, JwtTokenType.REFRESH), request, response);
    }
}
