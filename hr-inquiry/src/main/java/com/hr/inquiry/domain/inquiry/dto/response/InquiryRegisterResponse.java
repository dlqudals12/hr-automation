package com.hr.inquiry.domain.inquiry.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 등록 직후 상세 화면으로 이동할 문의 ID만 반환한다.
 */
@Getter
@RequiredArgsConstructor
@Schema(description = "문의 등록 응답")
public class InquiryRegisterResponse {
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "등록된 문의 ID")
    private final Long inquiryId;
}
