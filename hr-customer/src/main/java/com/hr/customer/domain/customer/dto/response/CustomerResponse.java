package com.hr.customer.domain.customer.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.customer.Customer;
import lombok.Getter;

/**
 * 고객사 관리 조회 결과다.
 */
@Getter
@Schema(description = "고객사 응답")
public class CustomerResponse {

    @Schema(description = "고객사 TSID. BIGINT를 문자열로 전달한다.")
    private final String id;
    @Schema(description = "고객사 코드")
    private final String customerCode;
    @Schema(description = "고객사명")
    private final String customerName;
    @Schema(description = "설명")
    private final String description;
    @Schema(description = "사용 여부")
    private final boolean useYn;

    /**
     * 고객사 생성
     */
    private CustomerResponse(Customer customer) {
        this.id = customer.getId().toString();
        this.customerCode = customer.getCustomerCode();
        this.customerName = customer.getCustomerName();
        this.description = customer.getDescription();
        this.useYn = customer.getUseYn();
    }

    /**
     * 고객사 응답 변환
     */
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer);
    }
}
