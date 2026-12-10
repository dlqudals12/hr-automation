package com.hr.customer.domain.group.dto.response;

import com.hr.core.data.model.entity.customer.CustomerGroup;
import lombok.Builder;
import lombok.Getter;

@Getter
public class GroupResponse {

    private final String id;
    private final String teamId;
    private final String groupName;
    private final String description;
    private final boolean enabledYn;

    @Builder
    public GroupResponse(String id, String teamId, String groupName, String description, boolean enabledYn) {
        this.id = id;
        this.teamId = teamId;
        this.groupName = groupName;
        this.description = description;
        this.enabledYn = enabledYn;
    }

    /**
     * CustomerGroup의 공개 응답 필드만 변환하고 식별자는 문자열로 유지한다.
     */
    public static GroupResponse from(CustomerGroup group) {
        return GroupResponse.builder()
                .id(group.getId().toString())
                .teamId(group.getTeamId().toString())
                .groupName(group.getGroupName())
                .description(group.getDescription())
                .enabledYn(group.isEnabledYn())
                .build();
    }
}
