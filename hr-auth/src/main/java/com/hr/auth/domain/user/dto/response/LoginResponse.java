package com.hr.auth.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Schema(description = "로그인 응답")
public class LoginResponse {

    @Schema(description = "로그인 후 API 인증에 사용하는 JWT 토큰")
    private final String token;
    @Schema(description = "로그인한 사용자 정보")
    private final UserResponse user;

    @Builder
    public LoginResponse(String token, UserResponse user) {
        this.token = token;
        this.user = user;
    }
}
