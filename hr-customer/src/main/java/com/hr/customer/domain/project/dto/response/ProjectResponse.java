package com.hr.customer.domain.project.dto.response;

import com.hr.core.data.model.entity.customer.Project;
import lombok.Builder;
import lombok.Getter;

@Getter
public class ProjectResponse {

    private final String id;
    private final String customerId;
    private final String projectName;
    private final String description;
    private final String gitUrl;
    private final boolean enabledYn;

    @Builder
    public ProjectResponse(String id, String customerId, String projectName, String description, String gitUrl, boolean enabledYn) {
        this.id = id;
        this.customerId = customerId;
        this.projectName = projectName;
        this.description = description;
        this.gitUrl = gitUrl;
        this.enabledYn = enabledYn;
    }

    /**
     * Project의 공개 응답 필드만 변환하고 식별자는 문자열로 유지한다.
     */
    public static ProjectResponse from(Project project) {
        return ProjectResponse.builder()
                .id(project.getId().toString())
                .customerId(project.getCustomerId().toString())
                .projectName(project.getProjectName())
                .description(project.getDescription())
                .gitUrl(project.getGitUrl())
                .enabledYn(project.isEnabledYn())
                .build();
    }
}
