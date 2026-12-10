package com.hr.inquiry.domain.inquiry.dto.response;

import com.hr.core.data.model.entity.inquiry.InquiryHistory;
import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 문의 상태 변경자와 변경 전후 상태를 상세 화면에 전달한다.
 */
@Getter
public class InquiryHistoryResponse {

    private final String id;
    private final InquiryStatus previousStatus;
    private final InquiryStatus inquiryStatus;
    private final String changedBy;
    private final LocalDateTime changedAt;

    @Builder
    public InquiryHistoryResponse(String id, InquiryStatus previousStatus, InquiryStatus inquiryStatus,
                                  String changedBy, LocalDateTime changedAt) {
        this.id = id;
        this.previousStatus = previousStatus;
        this.inquiryStatus = inquiryStatus;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    /**
     * DB 식별자를 브라우저에서 안전한 문자열로 변환한다.
     */
    public static InquiryHistoryResponse from(InquiryHistory history) {
        return InquiryHistoryResponse.builder()
                .id(history.getId().toString())
                .previousStatus(history.getPreviousStatus())
                .inquiryStatus(history.getInquiryStatus())
                .changedBy(history.getChangedBy())
                .changedAt(history.getChangedAt())
                .build();
    }
}
