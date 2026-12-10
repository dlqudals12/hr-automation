package com.hr.customer.domain.group.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CustomerAssignment {

    @NotNull
    private Long groupId;

    @NotNull
    private Long customerId;
}
