package com.hr.inquiry.domain.inquiry.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.hr.core.data.model.entity.inquiry.InquiryHistory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 문의 처리 이력 화면에 표시할 사건 정보를 제공한다.
 */
@Getter
@Schema(description = "문의 처리 이력 응답")
public class InquiryHistoryResponse {
    @JsonSerialize(using = ToStringSerializer.class)
    @Schema(description = "이력 ID")
    private final Long id;
    @Schema(description = "이력 유형")
    private final String historyType;
    @Schema(description = "이력 설명")
    private final String description;
    @Schema(description = "등록 로그인 ID")
    private final String createdBy;
    @Schema(description = "발생 일시")
    private final LocalDateTime createdAt;

    /**
     * 문의 이력 생성
     */
    private InquiryHistoryResponse(InquiryHistory entity) {
        this.id = entity.getId();
        this.historyType = entity.getHistoryType();
        this.description = entity.getDescription();
        this.createdBy = entity.getCreatedBy();
        this.createdAt = entity.getCreatedAt();
    }

    /**
     * 문의 이력 응답 변환
     */
    public static InquiryHistoryResponse from(InquiryHistory entity) {
        return new InquiryHistoryResponse(entity);
    }
}
