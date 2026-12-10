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

@Entity
@Table(name = "inquiry")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inquiry extends BaseEntity {

    @Column(name = "customerId", nullable = false)
    private Long customerId;

    @Column(name = "projectId")
    private Long projectId;

    @Column(name = "assigneeId")
    private Long assigneeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "sourceType", nullable = false, length = 30)
    private SourceType sourceType;

    @Column(name = "externalId", length = 100)
    private String externalId;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "LONGTEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "inquiryStatus", nullable = false, length = 30)
    private InquiryStatus inquiryStatus = InquiryStatus.RECEIVED;

    @Column(name = "statusChangedAt", nullable = false)
    private LocalDateTime statusChangedAt;

    @Column(name = "receivedAt", nullable = false)
    private LocalDateTime receivedAt;

    @Builder
    public Inquiry(Long customerId, Long projectId, Long assigneeId, SourceType sourceType,
                   String externalId, String title, String content) {
        this.customerId = customerId;
        this.projectId = projectId;
        this.assigneeId = assigneeId;
        this.sourceType = sourceType;
        this.externalId = externalId;
        this.title = title;
        this.content = content;
        this.receivedAt = LocalDateTime.now();
        this.inquiryStatus = InquiryStatus.RECEIVED;
        this.statusChangedAt = receivedAt;
    }

    /**
     * 명시적으로 문의 내용을 변경한다.
     */
    public void update(Long projectId, Long assigneeId, String title, String content) {
        this.projectId = projectId;
        this.assigneeId = assigneeId;
        this.title = title;
        this.content = content;
    }

    /**
     * 사용자가 명시적으로 선택한 상태를 적용하고 마지막 변경 시각을 기록한다.
     */
    public void changeStatus(InquiryStatus nextStatus, LocalDateTime changedAt) {
        if (nextStatus == null || changedAt == null) {
            throw new IllegalArgumentException("문의 상태와 변경 시각은 필수입니다.");
        }

        this.inquiryStatus = nextStatus;
        this.statusChangedAt = changedAt;
    }
}
