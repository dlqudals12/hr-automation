package com.hr.customer.domain.group.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class MemberAssignment {

    @NotNull
    private Long groupId;

    @NotNull
    private Long userId;
}
