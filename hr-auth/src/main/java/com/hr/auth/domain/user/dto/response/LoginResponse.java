package com.hr.auth.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Schema(description = "로그인 응답")
public class LoginResponse {

    @Schema(description = "로그인한 사용자 정보")
    private final UserResponse user;

    /**
     * 로그인 생성
     */
    @Builder
    public LoginResponse(UserResponse user) {
        this.user = user;
    }
}
