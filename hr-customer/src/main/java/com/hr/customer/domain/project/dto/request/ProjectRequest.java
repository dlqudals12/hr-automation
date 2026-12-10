package com.hr.customer.domain.project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ProjectRequest {

    @NotNull
    private Long customerId;

    @NotBlank
    private String projectName;

    private String description;

    private String gitUrl;
}
