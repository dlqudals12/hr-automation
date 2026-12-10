package com.hr.member.domain.user.dto.response;

import com.hr.core.data.model.entity.member.UserSetting;
import lombok.Builder;
import lombok.Getter;

@Getter
public class SettingResponse {

    private final String theme;
    private final String agentType;
    private final String model;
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
