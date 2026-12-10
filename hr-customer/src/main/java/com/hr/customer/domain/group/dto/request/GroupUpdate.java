package com.hr.customer.domain.group.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class GroupUpdate {

    @NotBlank
    private String groupName;

    private String description;

    private boolean enabledYn;

}
