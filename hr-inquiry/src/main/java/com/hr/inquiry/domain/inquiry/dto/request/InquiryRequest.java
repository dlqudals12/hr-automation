package com.hr.inquiry.domain.inquiry.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 문의 원문과 분류·담당 관계를 등록한다.
 */
@Getter
@NoArgsConstructor
@Schema(description = "문의 등록 요청")
public class InquiryRequest {
    @NotNull
    @Schema(description = "프로젝트 ID")
    private Long projectId;
    @Schema(description = "고객사 담당자 ID")
    private Long customerManagerId;
    @Schema(description = "카테고리 ID")
    private Long categoryId;
    @Schema(description = "내부 담당 사용자 ID")
    private Long userId;
    @Size(max = 125)
    @Schema(description = "직접 입력할 수 있는 외부 문의 ID")
    private String externalCommunityId;
    @NotBlank
    @Size(max = 125)
    @Schema(description = "문의 제목")
    private String title;
    @NotBlank
    @Schema(description = "문의 내용")
    private String content;
}
