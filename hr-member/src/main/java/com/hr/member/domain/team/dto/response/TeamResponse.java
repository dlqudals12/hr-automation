package com.hr.member.domain.team.dto.response;

import com.hr.core.data.model.entity.member.Team;
import lombok.Builder;
import lombok.Getter;

@Getter
public class TeamResponse {

    private final String id;
    private final String teamName;
    private final String description;
    private final boolean enabledYn;

    @Builder
    public TeamResponse(String id, String teamName, String description, boolean enabledYn) {
        this.id = id;
        this.teamName = teamName;
        this.description = description;
        this.enabledYn = enabledYn;
    }

    /**
     * Team의 공개 응답 필드만 변환하고 식별자는 문자열로 유지한다.
     */
    public static TeamResponse from(Team team) {
        return TeamResponse.builder()
                .id(team.getId().toString())
                .teamName(team.getTeamName())
                .description(team.getDescription())
                .enabledYn(team.isEnabledYn())
                .build();
    }
}
