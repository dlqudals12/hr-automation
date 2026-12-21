package com.hr.core.data.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 목록 검색 결과에 필요한 문의 필드만 담는다.
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "문의 목록 응답")
public class InquiryListResponse {

    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "문의 ID")
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "프로젝트 ID")
    private Long projectId;

    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "고객사 ID")
    private Long customerId;

    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "카테고리 ID")
    private Long categoryId;

    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "내부 담당자 ID")
    private Long userId;

    @Schema(description = "문의 제목")
    private String title;

    @Schema(description = "문의 상태")
    private InquiryStatus inquiryStatus;

    @Schema(description = "접수 일시")
    private LocalDateTime createdAt;
}
