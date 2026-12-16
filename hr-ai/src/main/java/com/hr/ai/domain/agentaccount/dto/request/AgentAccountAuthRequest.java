package com.hr.ai.domain.agentaccount.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 본인 Agent 계정의 인증 동작을 요청한다.
 */
@Getter
@Setter
@Schema(description = "Agent 계정 인증 요청")
public class AgentAccountAuthRequest {

    @NotNull
    @Schema(description = "Agent 계정 ID")
    private Long agentAccountId;
}
