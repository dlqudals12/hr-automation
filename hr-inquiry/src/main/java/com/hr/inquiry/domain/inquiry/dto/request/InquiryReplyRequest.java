package com.hr.inquiry.domain.inquiry.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 최종 답변을 확정할 때 사용한다.
 */
@Getter
@NoArgsConstructor
@Schema(description = "문의 답변 확정 요청")
public class InquiryReplyRequest {
    @NotNull
    @Schema(description = "문의 ID")
    private Long inquiryId;
    @NotBlank
    @Schema(description = "확정 답변 내용")
    private String replyContent;
}
