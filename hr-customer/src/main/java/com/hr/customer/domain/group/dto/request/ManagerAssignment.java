package com.hr.customer.domain.group.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ManagerAssignment {

    @NotNull
    private Long customerId;

    @NotNull
    private Long userId;
}
