package com.hr.ai.domain.agentinstruction.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;

@Getter
@Schema(description = "회사 공통 지침 저장 요청")
public class AgentInstructionGlobalRequest {

    @NotNull
    @Schema(description = "Markdown 본문")
    private String content;
}
