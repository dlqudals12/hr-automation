package com.hr.inquiry.domain.category.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 기존 문의 카테고리의 관리 정보를 변경한다.
 */
@Getter
@NoArgsConstructor
@Schema(description = "문의 카테고리 수정 요청")
public class InquiryCategoryUpdateRequest {
    @NotNull
    @Schema(description = "카테고리 ID")
    private Long id;
    @Schema(description = "상위 카테고리 ID")
    private Long parentId;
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
