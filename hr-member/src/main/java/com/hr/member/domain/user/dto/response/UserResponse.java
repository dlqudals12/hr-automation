package com.hr.member.domain.user.dto.response;

import com.hr.core.data.model.entity.member.Role;
import com.hr.core.data.model.entity.member.User;
import lombok.Builder;
import lombok.Getter;

@Getter
public class UserResponse {

    private final String id;
    private final String teamId;
    private final String userId;
    private final String email;
    private final String userName;
    private final Role role;
    private final boolean enabledYn;

    @Builder
    public UserResponse(String id, String teamId, String userId, String email,
                        String userName, Role role, boolean enabledYn) {
        this.id = id;
        this.teamId = teamId;
        this.userId = userId;
        this.email = email;
        this.userName = userName;
        this.role = role;
        this.enabledYn = enabledYn;
    }

    /**
     * 비밀번호를 제외한 회원 응답을 생성한다.
     */
    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId().toString())
                .teamId(user.getTeamId() == null ? null : user.getTeamId().toString())
                .userId(user.getUserId())
                .email(user.getEmail())
                .userName(user.getUserName())
                .role(user.getRole())
                .enabledYn(user.isEnabledYn())
                .build();
    }
}
