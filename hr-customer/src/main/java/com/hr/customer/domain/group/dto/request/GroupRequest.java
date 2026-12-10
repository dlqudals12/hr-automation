package com.hr.customer.domain.group.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class GroupRequest {

    @NotNull
    private Long teamId;

    @NotBlank
    private String groupName;

    private String description;
}
