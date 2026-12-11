package com.hr.customer.domain.project.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.project.Project;
import lombok.Getter;

/**
 * 프로젝트 관리 조회 결과다.
 */
@Getter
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

    private ProjectResponse(Project project) {
        this.id = project.getId().toString();
        this.customerId = project.getCustomerId().toString();
        this.customerManagerId = project.getCustomerManagerId() == null ? null : project.getCustomerManagerId().toString();
        this.groupId = project.getGroupId().toString();
        this.userId = project.getUserId().toString();
        this.projectCode = project.getProjectCode();
        this.projectName = project.getProjectName();
        this.description = project.getDescription();
        this.useYn = project.isUseYn();
    }

    /**
     * Entity를 API 응답으로 변환한다.
     */
    public static ProjectResponse from(Project project) {
        return new ProjectResponse(project);
    }
}
