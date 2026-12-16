package com.hr.auth.domain.user.controller;

import com.hr.core.global.response.SuccessResponse;
import com.hr.auth.domain.user.dto.request.LoginRequest;
import com.hr.auth.domain.user.dto.response.LoginResponse;
import com.hr.auth.domain.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "인증", description = "인증 API")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 로그인
     */
    @Operation(summary = "활성 사용자의 비밀번호를 확인하고 토큰을 발급한다.")
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = LoginResponse.class)))
    @SecurityRequirements
    @PostMapping("/login")
    public SuccessResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                                HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        return SuccessResponse.of(authService.login(request, httpRequest, httpResponse));
    }

    /**
     * JWT 갱신
     */
    @Operation(summary = "Refresh 쿠키로 Access·Refresh 쿠키를 갱신한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @SecurityRequirements
    @PostMapping("/refresh")
    public SuccessResponse<Void> refresh(HttpServletRequest request, HttpServletResponse response) {
        authService.refresh(request, response);
        return SuccessResponse.ok();
    }

    /**
     * 로그아웃
     */
    @Operation(summary = "Access·Refresh 쿠키를 삭제한다.")
    @ApiResponse(responseCode = "200", description = "OK")
    @SecurityRequirements
    @PostMapping("/logout")
    public SuccessResponse<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        authService.logout(request, response);
        return SuccessResponse.ok();
    }
}
