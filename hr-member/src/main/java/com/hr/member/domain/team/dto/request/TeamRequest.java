package com.hr.member.domain.team.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class TeamRequest {

    @NotBlank
    private String teamName;

    private String description;
}
