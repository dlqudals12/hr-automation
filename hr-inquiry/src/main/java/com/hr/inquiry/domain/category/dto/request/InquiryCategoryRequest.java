package com.hr.inquiry.domain.category.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 새 문의 카테고리의 필수 정보를 받는다.
 */
@Getter
@NoArgsConstructor
@Schema(description = "문의 카테고리 등록 요청")
public class InquiryCategoryRequest {
    @Schema(description = "상위 카테고리 ID")
    private Long parentId;
    @NotBlank
    @Size(max = 100)
    @Schema(description = "카테고리 코드")
    private String categoryCode;
    @NotBlank
    @Size(max = 200)
    @Schema(description = "카테고리명")
    private String categoryName;
    @Size(max = 500)
    @Schema(description = "설명")
    private String description;
    @Schema(description = "정렬 순서")
    private int sortOrder;
}
