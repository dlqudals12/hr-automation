package com.hr.auth.domain.user.service;

import com.hr.core.global.exception.BusinessException;
import com.hr.core.global.response.ResponseCode;
import com.hr.auth.config.security.jwt.JwtService;
import com.hr.auth.data.repository.user.UserRepository;
import com.hr.auth.domain.user.dto.request.LoginRequest;
import com.hr.auth.domain.user.dto.response.LoginResponse;
import com.hr.auth.domain.user.dto.response.UserResponse;
import lombok.RequiredArgsConstructor;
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
    private final JwtService jwtService;

    /**
     * 활성 사용자의 비밀번호를 검증한 뒤 JWT를 발급한다.
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        // 존재하지 않는 사용자와 틀린 비밀번호를 동일한 401로 처리한다.
        var user = userRepository.findByLoginId(request.getLoginId())
                .orElseThrow(() -> new BusinessException(ResponseCode.UNAUTHORIZED));

        // 중지 계정과 비밀번호 오류에 같은 응답을 사용해 계정 상태를 노출하지 않는다.
        if (!user.isUseYn() || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResponseCode.UNAUTHORIZED);
        }

        // USER 스키마에 로그인 일시가 없으므로 인증 결과만 반환한다.
        return new LoginResponse(jwtService.issue(user.getLoginId()), UserResponse.from(user));
    }
}
