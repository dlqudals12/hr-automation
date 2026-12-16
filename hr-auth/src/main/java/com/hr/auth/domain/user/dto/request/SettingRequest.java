package com.hr.auth.domain.user.dto.request;

import com.hr.core.data.model.entity.agent.AgentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
@Schema(description = "개인 설정 요청")
public class SettingRequest {

    @NotNull
    @Pattern(regexp = "LIGHT|DARK")
    @Schema(description = "화면 테마")
    private String theme;

    @Schema(description = "사용할 AI 에이전트 유형")
    private AgentType agentType;

    @Schema(description = "사용할 AI 모델")
    private String model;

    @Schema(description = "AI 추론 수준")
    private String reasoningEffort;
}
