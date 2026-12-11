package com.hr.auth.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.user.UserSetting;
import lombok.Builder;
import lombok.Getter;

@Getter
@Schema(description = "개인 설정 응답")
public class SettingResponse {

    @Schema(description = "화면 테마")
    private final String theme;
    @Schema(description = "사용할 AI 에이전트 유형")
    private final String agentType;
    @Schema(description = "사용할 AI 모델")
    private final String model;
    @Schema(description = "AI 추론 수준")
    private final String reasoningEffort;

    @Builder
    public SettingResponse(String theme, String agentType, String model, String reasoningEffort) {
        this.theme = theme;
        this.agentType = agentType;
        this.model = model;
        this.reasoningEffort = reasoningEffort;
    }

    /**
     * UserSetting의 공개 응답 필드만 변환하고 식별자는 문자열로 유지한다.
     */
    public static SettingResponse from(UserSetting setting) {
        return SettingResponse.builder()
                .theme(setting.getTheme())
                .agentType(setting.getAgentType())
                .model(setting.getModel())
                .reasoningEffort(setting.getReasoningEffort())
                .build();
    }
}
