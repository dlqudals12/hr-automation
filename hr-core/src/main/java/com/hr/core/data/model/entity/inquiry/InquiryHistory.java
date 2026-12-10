package com.hr.core.data.model.entity.inquiry;

import com.hr.core.data.model.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 문의 상태가 변경될 때 이전 상태와 새 상태, 변경자를 보존한다.
 */
@Entity
@Table(name = "inquiry_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InquiryHistory extends BaseEntity {

    @Column(name = "inquiryId", nullable = false)
    private Long inquiryId;

    @Enumerated(EnumType.STRING)
    @Column(name = "previousStatus", length = 30)
    private InquiryStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "inquiryStatus", nullable = false, length = 30)
    private InquiryStatus inquiryStatus;

    @Column(name = "changedBy", nullable = false)
    private String changedBy;

    @Column(name = "changedAt", nullable = false)
    private LocalDateTime changedAt;

    @Builder
    public InquiryHistory(Long inquiryId, InquiryStatus previousStatus, InquiryStatus inquiryStatus,
                          String changedBy, LocalDateTime changedAt) {
        this.inquiryId = inquiryId;
        this.previousStatus = previousStatus;
        this.inquiryStatus = inquiryStatus;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }
}
