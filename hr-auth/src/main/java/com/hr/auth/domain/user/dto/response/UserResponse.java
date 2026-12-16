package com.hr.auth.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import lombok.Getter;
import lombok.Builder;

/**
 * 비밀번호를 제외한 사용자 정보를 전달한다.
 */
@Getter
@Builder
@Schema(description = "사용자 응답")
public class UserResponse {

    @Schema(description = "사용자 TSID. BIGINT를 문자열로 전달한다.")
    private final String id;
    @Schema(description = "팀 식별자")
    private final String teamId;
    @Schema(description = "담당 그룹 식별자")
    private final String groupId;
    @Schema(description = "로그인 ID")
    private final String loginId;
    @Schema(description = "사용자명")
    private final String userName;
    @Schema(description = "이메일 주소")
    private final String email;
    @Schema(description = "전화번호")
    private final String phoneNumber;
    @Schema(description = "권한. USER 또는 ADMIN")
    private final Role roleType;
    @Schema(description = "그룹장 여부")
    private final boolean leaderYn;
    @Schema(description = "사용 여부")
    private final boolean useYn;

    /**
     * 사용자 응답 변환
     */
    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId().toString())
                .teamId(user.getTeam().getId().toString())
                .groupId(user.getTeamGroup() == null ? null : user.getTeamGroup().getId().toString())
                .loginId(user.getLoginId())
                .userName(user.getUserName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .roleType(user.getRoleType())
                .leaderYn(user.getLeaderYn())
                .useYn(user.getUseYn())
                .build();
    }
}
