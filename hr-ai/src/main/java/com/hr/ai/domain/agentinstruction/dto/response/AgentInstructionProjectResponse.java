package com.hr.ai.domain.agentinstruction.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import com.hr.core.data.model.entity.project.Project;

@Getter
@Builder
@Schema(description = "지침 적용 프로젝트")
public class AgentInstructionProjectResponse {

    @Schema(description = "프로젝트 ID")
    private final String id;

    @Schema(description = "고객사명")
    private final String customerName;

    @Schema(description = "프로젝트명")
    private final String projectName;

    /**
     * 적용 프로젝트 응답 변환
     */
    public static AgentInstructionProjectResponse from(Project project) {
        // 고객사와 프로젝트를 함께 표시한다.
        return AgentInstructionProjectResponse.builder()
                .id(project.getId().toString())
                .customerName(project.getCustomer().getCustomerName())
                .projectName(project.getProjectName())
                .build();
    }
}
