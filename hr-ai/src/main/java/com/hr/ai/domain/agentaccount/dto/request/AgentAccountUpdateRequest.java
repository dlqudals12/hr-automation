package com.hr.ai.domain.agentaccount.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 본인 Agent 계정의 표시명을 수정한다.
 */
@Getter
@Setter
@Schema(description = "Agent 계정 수정 요청")
public class AgentAccountUpdateRequest {

    @NotNull
    @Schema(description = "Agent 계정 ID")
    private Long id;

    @NotBlank
    @Size(max = 125)
    @Schema(description = "계정 표시명")
    private String accountName;
}
