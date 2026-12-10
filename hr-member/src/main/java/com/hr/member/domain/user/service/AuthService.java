package com.hr.member.domain.user.service;

import com.hr.member.config.security.jwt.JwtService;
import com.hr.member.data.repository.user.UserRepository;
import com.hr.member.domain.user.dto.request.LoginRequest;
import com.hr.member.domain.user.dto.response.LoginResponse;
import com.hr.member.domain.user.dto.response.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    /**
     * 활성 회원의 비밀번호를 검증하고 로그인 시간을 기록한 뒤 JWT를 발급한다.
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        // 존재하지 않는 회원과 틀린 비밀번호를 동일한 401로 처리해 계정 존재를 노출하지 않는다.
        var user = users.findByUserId(request.getUserId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (!user.isEnabledYn() || !encoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // 인증 성공에만 감사 시간을 갱신하고 서명된 단기 토큰을 반환한다.
        user.recordLogin();
        return new LoginResponse(jwt.issue(user.getUserId()), UserResponse.from(user));
    }
}
