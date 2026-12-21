package com.hr.ai.domain.agentinstruction.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;

import java.util.List;

@Getter
@Schema(description = "공통 프로젝트 지침 등록 요청")
public class AgentInstructionRequest {

    @NotBlank
    @Size(max = 125)
    @Schema(description = "지침명")
    private String title;

    @NotNull
    @Schema(description = "Markdown 본문")
    private String content;

    @NotNull
    @Schema(description = "사용 여부")
    private Boolean useYn;

    @NotEmpty
    @Schema(description = "적용 프로젝트 ID 목록")
    private List<@NotNull @Positive Long> projectIds;
}
