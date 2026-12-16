package com.hr.inquiry.domain.inquiry.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 분석 시작 전 문의 원문을 수정한다.
 */
@Getter
@NoArgsConstructor
@Schema(description = "문의 수정 요청")
public class InquiryUpdateRequest {
    @NotNull
    @Schema(description = "문의 ID")
    private Long inquiryId;
    @Schema(description = "카테고리 ID")
    private Long categoryId;
    @Schema(description = "내부 담당 사용자 ID")
    private Long userId;
    @NotBlank
    @Size(max = 125)
    @Schema(description = "문의 제목")
    private String title;
    @NotBlank
    @Schema(description = "문의 내용")
    private String content;
}
