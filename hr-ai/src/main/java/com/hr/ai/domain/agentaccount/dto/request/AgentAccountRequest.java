package com.hr.ai.domain.agentaccount.dto.request;

import com.hr.core.data.model.entity.agent.AgentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 로그인 사용자에게 Agent 계정을 등록한다.
 */
@Getter
@Setter
@Schema(description = "Agent 계정 등록 요청")
public class AgentAccountRequest {

    @NotNull
    @Schema(description = "Agent 유형. 현재 CODEX만 지원")
    private AgentType agentType;

    @NotBlank
    @Size(max = 125)
    @Schema(description = "계정 표시명")
    private String accountName;
}
