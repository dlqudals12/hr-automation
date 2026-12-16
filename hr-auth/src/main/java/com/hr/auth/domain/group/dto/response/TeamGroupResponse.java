package com.hr.auth.domain.group.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.user.TeamGroup;
import lombok.Getter;

/**
 * 팀 그룹 관리 조회 결과다.
 */
@Getter
@Schema(description = "담당 그룹 응답")
public class TeamGroupResponse {

    @Schema(description = "식별자. BIGINT를 문자열로 전달한다.")
    private final String id;
    @Schema(description = "팀 식별자")
    private final String teamId;
    @Schema(description = "담당 그룹명")
    private final String groupName;
    @Schema(description = "설명")
    private final String description;
    @Schema(description = "사용 여부")
    private final boolean useYn;

    /**
     * 팀 그룹 생성
     */
    private TeamGroupResponse(TeamGroup teamGroup) {
        this.id = teamGroup.getId().toString();
        this.teamId = teamGroup.getTeam().getId().toString();
        this.groupName = teamGroup.getGroupName();
        this.description = teamGroup.getDescription();
        this.useYn = teamGroup.getUseYn();
    }

    /**
     * 팀 그룹 응답 변환
     */
    public static TeamGroupResponse from(TeamGroup teamGroup) {
        return new TeamGroupResponse(teamGroup);
    }
}
