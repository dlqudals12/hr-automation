package com.hr.customer.domain.customer.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CustomerRequest {

    private String externalId;

    @NotBlank
    private String customerCode;

    @NotBlank
    private String customerName;

    private String description;
}
