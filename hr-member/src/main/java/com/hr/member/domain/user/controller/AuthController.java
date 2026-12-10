package com.hr.member.domain.user.controller;

import com.hr.member.domain.user.dto.request.LoginRequest;
import com.hr.member.domain.user.dto.response.LoginResponse;
import com.hr.member.domain.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "인증", description = "인증 API")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService auth;

    /**
     * 활성 회원의 비밀번호를 확인하고 토큰을 발급한다.
     */
    @Operation(summary = "활성 회원의 비밀번호를 확인하고 토큰을 발급한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @SecurityRequirements
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return auth.login(request);
    }
}
