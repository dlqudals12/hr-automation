package com.hr.auth.domain.team.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.user.Team;
import lombok.Getter;

/**
 * 팀 관리 조회 결과다.
 */
@Getter
@Schema(description = "팀 응답")
public class TeamResponse {

    @Schema(description = "식별자. BIGINT를 문자열로 전달한다.")
    private final String id;
    @Schema(description = "팀명")
    private final String teamName;
    @Schema(description = "설명")
    private final String description;
    @Schema(description = "사용 여부")
    private final boolean useYn;

    /**
     * 팀 생성
     */
    private TeamResponse(Team team) {
        this.id = team.getId().toString();
        this.teamName = team.getTeamName();
        this.description = team.getDescription();
        this.useYn = team.getUseYn();
    }

    /**
     * 팀 응답 변환
     */
    public static TeamResponse from(Team team) {
        return new TeamResponse(team);
    }
}
