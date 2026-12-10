package com.hr.member.domain.user.dto.request;

import com.hr.core.data.model.entity.member.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UserRequest {

    private Long teamId;

    @NotBlank
    @Size(max = 20)
    private String userId;

    @NotBlank
    private String password;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String userName;

    @NotNull
    private Role role;
}
