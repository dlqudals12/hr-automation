package com.hr.member.domain.user.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class SettingRequest {

    @NotNull
    @Pattern(regexp = "LIGHT|DARK")
    private String theme;

    private String agentType;

    private String model;

    private String reasoningEffort;
}
