package com.hr.customer.domain.project.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class ProjectUpdate {

    @NotBlank
    private String projectName;

    private String description;

    private String gitUrl;

    private boolean enabledYn;
}
