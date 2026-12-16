package com.hr.inquiry.domain.inquiry.dto.request;

import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 접수 또는 반려 상태와 사유를 전달한다.
 */
@Getter
@NoArgsConstructor
@Schema(description = "문의 상태 변경 요청")
public class InquiryStatusRequest {
    @NotNull
    @Schema(description = "문의 ID")
    private Long inquiryId;
    @NotNull
    @Schema(description = "변경 상태: IN_PROGRESS 또는 REJECTED")
    private InquiryStatus inquiryStatus;
    @Schema(description = "반려 사유")
    private String reason;
}
