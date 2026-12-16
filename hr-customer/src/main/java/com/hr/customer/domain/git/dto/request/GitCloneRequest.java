package com.hr.customer.domain.git.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 프로젝트 Git 저장소 clone 요청.
 */
@Getter
@Setter
@Schema(description = "Git 저장소 clone 요청")
public class GitCloneRequest {

    @NotNull
    @Schema(description = "Git 저장소 ID")
    private Long gitRepositoryId;

    @NotNull
    @Schema(description = "프로젝트 ID")
    private Long projectId;

    @NotNull
    @Schema(description = "복제할 환경. DEV 또는 PROD")
    private String environmentType;

    @Size(max = 255)
    @Schema(description = "이번 HTTPS 복제에만 사용할 Git 사용자 ID", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String username;

    @Size(max = 2048)
    @Schema(description = "이번 HTTPS 복제에만 사용할 비밀번호 또는 액세스 토큰", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;
}
