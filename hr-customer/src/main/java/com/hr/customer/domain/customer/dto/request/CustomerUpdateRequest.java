package com.hr.customer.domain.customer.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import lombok.Getter;

@Getter
@Schema(description = "고객사 수정 요청")
public class CustomerUpdateRequest {

    @NotNull
    @Schema(description = "수정 대상 ID")
    private Long id;

    @Size(max = 100)
    @Schema(description = "고객사 코드")
    private String customerCode;

    @NotBlank
    @Size(max = 200)
    @Schema(description = "고객사명")
    private String customerName;

    @Size(max = 500)
    @Schema(description = "설명")
    private String description;

}
