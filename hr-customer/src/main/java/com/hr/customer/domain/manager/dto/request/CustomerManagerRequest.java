package com.hr.customer.domain.manager.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import lombok.Getter;

@Getter
@Schema(description = "고객사 담당자 요청")
public class CustomerManagerRequest {

    @NotNull
    @Schema(description = "소속 고객사 ID")
    private Long customerId;

    @Size(max = 100)
    @Schema(description = "외부 시스템에서 전달받는 담당자 식별 키")
    private String externalPid;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "고객사 담당자명")
    private String managerName;

    @Size(max = 100)
    @Schema(description = "부서명")
    private String departmentName;

    @Size(max = 100)
    @Schema(description = "직책명")
    private String positionName;

    @Size(max = 255)
    @Email
    @Schema(description = "이메일 주소")
    private String email;

    @Size(max = 30)
    @Schema(description = "전화번호")
    private String phoneNumber;

    @Size(max = 500)
    @Schema(description = "설명")
    private String description;

}
