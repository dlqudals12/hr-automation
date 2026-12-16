package com.hr.customer.domain.project.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.project.Project;
import lombok.Getter;
import lombok.Builder;

/**
 * 프로젝트 관리 조회 결과다.
 */
@Getter
@Builder
@Schema(description = "프로젝트 응답")
public class ProjectResponse {

    @Schema(description = "식별자. BIGINT를 문자열로 전달한다.")
    private final String id;
    @Schema(description = "고객사 식별자")
    private final String customerId;
    @Schema(description = "고객사 담당자 식별자")
    private final String customerManagerId;
    @Schema(description = "담당 그룹 식별자")
    private final String groupId;
    @Schema(description = "사용자 식별자")
    private final String userId;
    @Schema(description = "프로젝트 코드")
    private final String projectCode;
    @Schema(description = "프로젝트명")
    private final String projectName;
    @Schema(description = "설명")
    private final String description;
    @Schema(description = "사용 여부")
    private final boolean useYn;

    /**
     * 프로젝트 응답 변환
     */
    public static ProjectResponse from(Project project) {
        return ProjectResponse.builder()
                .id(project.getId().toString())
                .customerId(project.getCustomer().getId().toString())
                .customerManagerId(project.getCustomerManager() == null
                        ? null : project.getCustomerManager().getId().toString())
                .groupId(project.getTeamGroup().getId().toString())
                .userId(project.getUser().getId().toString())
                .projectCode(project.getProjectCode())
                .projectName(project.getProjectName())
                .description(project.getDescription())
                .useYn(project.getUseYn())
                .build();
    }
}
