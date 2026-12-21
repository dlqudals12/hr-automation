package com.hr.ai.domain.agentinstruction.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;

@Getter
@Schema(description = "공통 프로젝트 지침 수정 요청")
public class AgentInstructionUpdateRequest extends AgentInstructionRequest {

    @NotNull
    @Positive
    @Schema(description = "수정할 지침 ID")
    private Long id;
}
