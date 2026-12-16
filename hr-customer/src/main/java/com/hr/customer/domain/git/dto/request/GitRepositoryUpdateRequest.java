package com.hr.customer.domain.git.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 프로젝트 Git 저장소 수정 요청.
 */
@Getter
@Setter
@Schema(description = "프로젝트 Git 저장소 수정 요청")
public class GitRepositoryUpdateRequest {

    @NotNull
    @Schema(description = "Git 저장소 ID")
    private Long id;

    @NotNull
    @Schema(description = "프로젝트 ID")
    private Long projectId;

    @NotBlank
    @Size(max = 200)
    @Schema(description = "저장소명")
    private String repositoryName;

    @NotBlank
    @Size(max = 1000)
    @Schema(description = "원격 Git 주소")
    private String repositoryUrl;

    @Size(max = 255)
    @Schema(description = "개발 환경 브랜치")
    private String devBranch;

    @NotBlank
    @Size(max = 255)
    @Schema(description = "운영 환경 브랜치")
    private String prodBranch;

    @Size(max = 500)
    @Schema(description = "저장소 설명")
    private String description;

    @Schema(description = "표시 순서")
    private Integer sortOrder;
}
