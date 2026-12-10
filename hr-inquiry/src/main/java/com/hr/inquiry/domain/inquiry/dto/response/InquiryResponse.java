package com.hr.inquiry.domain.inquiry.dto.response;

import com.hr.core.data.model.entity.inquiry.Inquiry;
import com.hr.core.data.model.entity.inquiry.InquiryStatus;
import com.hr.core.data.model.entity.inquiry.SourceType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class InquiryResponse {

    private final String id;
    private final String customerId;
    private final String projectId;
    private final String assigneeId;
    private final SourceType sourceType;
    private final String externalId;
    private final String title;
    private final String content;
    private final InquiryStatus inquiryStatus;
    private final LocalDateTime receivedAt;
    private final LocalDateTime statusChangedAt;

    @Builder
    public InquiryResponse(String id, String customerId, String projectId, String assigneeId,
                           SourceType sourceType, String externalId, String title, String content,
                           InquiryStatus inquiryStatus, LocalDateTime receivedAt, LocalDateTime statusChangedAt) {
        this.id = id;
        this.customerId = customerId;
        this.projectId = projectId;
        this.assigneeId = assigneeId;
        this.sourceType = sourceType;
        this.externalId = externalId;
        this.title = title;
        this.content = content;
        this.inquiryStatus = inquiryStatus;
        this.receivedAt = receivedAt;
        this.statusChangedAt = statusChangedAt;
    }

    /**
     * BIGINT 식별자를 문자열로 변환한다.
     */
    public static InquiryResponse from(Inquiry inquiry) {
        return InquiryResponse.builder()
                .id(inquiry.getId().toString())
                .customerId(inquiry.getCustomerId().toString())
                .projectId(inquiry.getProjectId() == null ? null : inquiry.getProjectId().toString())
                .assigneeId(inquiry.getAssigneeId() == null ? null : inquiry.getAssigneeId().toString())
                .sourceType(inquiry.getSourceType())
                .externalId(inquiry.getExternalId())
                .title(inquiry.getTitle())
                .content(inquiry.getContent())
                .inquiryStatus(inquiry.getInquiryStatus())
                .receivedAt(inquiry.getReceivedAt())
                .statusChangedAt(inquiry.getStatusChangedAt())
                .build();
    }
}
