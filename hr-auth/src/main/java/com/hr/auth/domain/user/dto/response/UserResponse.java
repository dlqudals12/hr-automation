package com.hr.auth.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.user.Role;
import com.hr.core.data.model.entity.user.User;
import lombok.Getter;

/**
 * 비밀번호를 제외한 사용자 정보를 전달한다.
 */
@Getter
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

    private UserResponse(User user) {
        this.id = user.getId().toString();
        this.teamId = user.getTeamId().toString();
        this.groupId = user.getGroupId() == null ? null : user.getGroupId().toString();
        this.loginId = user.getLoginId();
        this.userName = user.getUserName();
        this.email = user.getEmail();
        this.phoneNumber = user.getPhoneNumber();
        this.roleType = user.getRoleType();
        this.leaderYn = user.isLeaderYn();
        this.useYn = user.isUseYn();
    }

    /**
     * 비밀값을 제외하고 Entity를 응답으로 변환한다.
     */
    public static UserResponse from(User user) {
        return new UserResponse(user);
    }
}
