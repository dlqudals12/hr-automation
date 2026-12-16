package com.hr.customer.domain.project.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import lombok.Getter;

@Getter
@Schema(description = "프로젝트 수정 요청")
public class ProjectUpdateRequest {

    @NotNull
    @Schema(description = "수정 대상 ID")
    private Long id;

    @NotNull
    @Schema(description = "고객사 식별자")
    private Long customerId;

    @Schema(description = "고객사 담당자 식별자")
    private Long customerManagerId;

    @NotNull
    @Schema(description = "담당 그룹 식별자")
    private Long groupId;

    @NotNull
    @Schema(description = "사용자 식별자")
    private Long userId;

    @Size(max = 100)
    @Schema(description = "프로젝트 코드")
    private String projectCode;

    @NotBlank
    @Size(max = 200)
    @Schema(description = "프로젝트명")
    private String projectName;

    @Size(max = 500)
    @Schema(description = "설명")
    private String description;

}
