package com.hr.core.data.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.hr.core.data.model.entity.inquiry.InquiryCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 분류 목록과 선택 항목에 공통으로 사용하는 응답이다.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Schema(description = "문의 카테고리 응답")
public class InquiryCategoryResponse {
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "카테고리 ID")
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "상위 카테고리 ID")
    private Long parentId;
    @Schema(description = "계층 깊이")
    private int level;
    @Schema(description = "카테고리 코드")
    private String categoryCode;
    @Schema(description = "카테고리명")
    private String categoryName;
    @Schema(description = "설명")
    private String description;
    @Schema(description = "정렬 순서")
    private int sortOrder;
    @Schema(description = "사용 여부")
    private boolean useYn;

    /**
     * 문의 카테고리 응답 변환
     */
    public static InquiryCategoryResponse from(InquiryCategory entity) {
        return InquiryCategoryResponse.builder()
                .id(entity.getId())
                .parentId(entity.getParentInquiryCategory() == null ? null : entity.getParentInquiryCategory().getId())
                .level(entity.getLevel())
                .categoryCode(entity.getCategoryCode())
                .categoryName(entity.getCategoryName())
                .description(entity.getDescription())
                .sortOrder(entity.getSortOrder())
                .useYn(entity.getUseYn())
                .build();
    }
}
