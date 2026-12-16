package com.hr.ai.domain.agentaccount.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 본인 Agent 계정의 사용 여부를 변경한다.
 */
@Getter
@Setter
@Schema(description = "Agent 계정 사용 여부 요청")
public class AgentAccountUseRequest {

    @NotNull
    @Schema(description = "Agent 계정 ID")
    private Long id;

    @NotNull
    @Schema(description = "사용 여부")
    private Boolean useYn;
}
