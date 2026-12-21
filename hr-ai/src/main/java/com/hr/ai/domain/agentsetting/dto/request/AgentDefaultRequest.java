package com.hr.ai.domain.agentsetting.dto.request;

import com.hr.core.data.model.entity.agent.AgentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

/**
 * 사용자 기본 Agent 선택을 전달한다.
 */
@Getter
@Schema(description = "기본 AI Agent 변경 요청")
public class AgentDefaultRequest {

    @NotNull
    @Schema(description = "기본으로 사용할 Agent 유형")
    private AgentType agentType;
}
