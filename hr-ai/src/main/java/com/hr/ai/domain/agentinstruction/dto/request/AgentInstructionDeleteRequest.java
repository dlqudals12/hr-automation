package com.hr.ai.domain.agentinstruction.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;

@Getter
@Schema(description = "공통 프로젝트 지침 삭제 요청")
public class AgentInstructionDeleteRequest {

    @NotNull
    @Positive
    @Schema(description = "삭제할 지침 ID")
    private Long id;
}
