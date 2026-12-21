package com.hr.ai.domain.agentsetting.dto.response;

import com.hr.core.data.model.entity.agent.AgentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * 실행 지원 상태와 현재 사용자의 기본 Agent를 제공한다.
 */
@Getter
@Builder
@Schema(description = "AI Agent 설정 조회 결과")
public class AgentSettingResponse {

    @Schema(description = "저장된 기본 Agent 유형")
    private final AgentType agentType;

    @Schema(description = "Agent 유형별 표시명과 실행 지원 여부")
    private final List<AgentOptionResponse> agents;

    /**
     * Agent 선택 항목을 표시한다.
     */
    @Getter
    @Builder
    @Schema(description = "AI Agent 선택 항목")
    public static class AgentOptionResponse {

        @Schema(description = "Agent 유형")
        private final AgentType agentType;

        @Schema(description = "Agent 표시명")
        private final String description;

        @Schema(description = "서버 실행 구현 등록 여부")
        private final boolean supported;
    }
}
