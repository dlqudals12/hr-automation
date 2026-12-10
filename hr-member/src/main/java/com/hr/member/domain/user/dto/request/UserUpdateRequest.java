package com.hr.member.domain.user.dto.request;

import com.hr.core.data.model.entity.member.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class UserUpdateRequest {

    private Long teamId;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String userName;

    @NotNull
    private Role role;

    private boolean enabledYn;
}
