package com.hr.member.domain.user.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
public class LoginResponse {

    private final String token;
    private final UserResponse user;

    @Builder
    public LoginResponse(String token, UserResponse user) {
        this.token = token;
        this.user = user;
    }
}
