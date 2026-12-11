package com.hr.auth.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
@Schema(description = "로그인 요청")
public class LoginRequest {

    @NotBlank
    @Schema(description = "로그인 ID")
    private String loginId;

    @NotBlank
    @Schema(description = "로그인 비밀번호", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;
}
