package com.hr.customer.domain.project.dto.response;

import com.hr.core.data.model.entity.customer.EnvironmentType;
import com.hr.core.data.model.entity.customer.ProjectEnvironment;
import lombok.Builder;
import lombok.Getter;

@Getter
public class EnvironmentResponse {

    private final String id;
    private final String projectId;
    private final EnvironmentType environmentType;
    private final String branchName;
    private final boolean enabledYn;

    @Builder
    public EnvironmentResponse(String id, String projectId, EnvironmentType environmentType, String branchName, boolean enabledYn) {
        this.id = id;
        this.projectId = projectId;
        this.environmentType = environmentType;
        this.branchName = branchName;
        this.enabledYn = enabledYn;
    }

    /**
     * ProjectEnvironment의 공개 응답 필드만 변환하고 식별자는 문자열로 유지한다.
     */
    public static EnvironmentResponse from(ProjectEnvironment environment) {
        return EnvironmentResponse.builder()
                .id(environment.getId().toString())
                .projectId(environment.getProjectId().toString())
                .environmentType(environment.getEnvironmentType())
                .branchName(environment.getBranchName())
                .enabledYn(environment.isEnabledYn())
                .build();
    }
}
