package com.hr.auth.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.user.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import lombok.Getter;

@Getter
@Schema(description = "사용자 요청")
public class UserRequest {

    @NotNull
    @Schema(description = "팀 식별자")
    private Long teamId;

    @Schema(description = "담당 그룹 식별자")
    private Long groupId;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "로그인 ID")
    private String loginId;

    @NotBlank
    @Size(min = 12)
    @Schema(description = "로그인 비밀번호", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "사용자명")
    private String userName;

    @Email
    @Schema(description = "이메일 주소")
    private String email;

    @Schema(description = "전화번호")
    private String phoneNumber;

    @NotNull
    @Schema(description = "권한. USER 또는 ADMIN")
    private Role roleType;

    @Schema(description = "그룹장 여부")
    private boolean leaderYn;
}
