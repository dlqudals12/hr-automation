package com.hr.customer.domain.git.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Git 저장소 사용 여부 변경 요청.
 */
@Getter
@Setter
@Schema(description = "Git 저장소 사용 여부 변경 요청")
public class GitRepositoryUseRequest {

    @NotNull
    @Schema(description = "Git 저장소 ID")
    private Long id;

    @NotNull
    @Schema(description = "프로젝트 ID")
    private Long projectId;

    @NotNull
    @Schema(description = "사용 여부")
    private Boolean useYn;
}
