package com.hr.customer.domain.project.dto.request;

import com.hr.core.data.model.entity.customer.EnvironmentType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class EnvironmentRequest {

    @NotNull
    private EnvironmentType environmentType;

    private String branchName;
}
