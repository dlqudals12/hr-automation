package com.hr.customer.domain.manager.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hr.core.data.model.entity.customer.CustomerManager;
import lombok.Getter;

/**
 * 고객사 담당자 관리 조회 결과다.
 */
@Getter
@Schema(description = "고객사 담당자 응답")
public class CustomerManagerResponse {

    @Schema(description = "식별자. BIGINT를 문자열로 전달한다.")
    private final String id;
    @Schema(description = "고객사 식별자")
    private final String customerId;
    @Schema(description = "외부 시스템에서 전달받는 담당자 식별 키")
    private final String externalPid;
    @Schema(description = "고객사 담당자명")
    private final String managerName;
    @Schema(description = "부서명")
    private final String departmentName;
    @Schema(description = "직책명")
    private final String positionName;
    @Schema(description = "이메일 주소")
    private final String email;
    @Schema(description = "전화번호")
    private final String phoneNumber;
    @Schema(description = "설명")
    private final String description;
    @Schema(description = "사용 여부")
    private final boolean useYn;

    private CustomerManagerResponse(CustomerManager customerManager) {
        this.id = customerManager.getId().toString();
        this.customerId = customerManager.getCustomerId().toString();
        this.externalPid = customerManager.getExternalPid();
        this.managerName = customerManager.getManagerName();
        this.departmentName = customerManager.getDepartmentName();
        this.positionName = customerManager.getPositionName();
        this.email = customerManager.getEmail();
        this.phoneNumber = customerManager.getPhoneNumber();
        this.description = customerManager.getDescription();
        this.useYn = customerManager.isUseYn();
    }

    /**
     * Entity를 API 응답으로 변환한다.
     */
    public static CustomerManagerResponse from(CustomerManager customerManager) {
        return new CustomerManagerResponse(customerManager);
    }
}
