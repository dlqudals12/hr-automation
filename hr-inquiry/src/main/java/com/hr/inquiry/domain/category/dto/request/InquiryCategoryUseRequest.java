package com.hr.inquiry.domain.category.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 문의 카테고리의 선택 가능 여부를 변경한다.
 */
@Getter
@NoArgsConstructor
@Schema(description = "문의 카테고리 사용 여부 변경 요청")
public class InquiryCategoryUseRequest {
    @NotNull
    @Schema(description = "카테고리 ID")
    private Long id;
    @NotNull
    @Schema(description = "사용 여부")
    private Boolean useYn;
}
