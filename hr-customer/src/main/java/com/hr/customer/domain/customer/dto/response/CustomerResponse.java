package com.hr.customer.domain.customer.dto.response;

import com.hr.core.data.model.entity.customer.Customer;
import lombok.Builder;
import lombok.Getter;

@Getter
public class CustomerResponse {

    private final String id;
    private final String externalId;
    private final String customerCode;
    private final String customerName;
    private final String description;
    private final boolean enabledYn;

    @Builder
    public CustomerResponse(String id, String externalId, String customerCode, String customerName, String description, boolean enabledYn) {
        this.id = id;
        this.externalId = externalId;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.description = description;
        this.enabledYn = enabledYn;
    }

    /**
     * Customer의 공개 응답 필드만 변환하고 식별자는 문자열로 유지한다.
     */
    public static CustomerResponse from(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId().toString())
                .externalId(customer.getExternalId())
                .customerCode(customer.getCustomerCode())
                .customerName(customer.getCustomerName())
                .description(customer.getDescription())
                .enabledYn(customer.isEnabledYn())
                .build();
    }
}
