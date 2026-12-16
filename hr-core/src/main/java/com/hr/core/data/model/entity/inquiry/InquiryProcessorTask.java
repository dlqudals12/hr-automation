package com.hr.core.data.model.entity.inquiry;

import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import com.hr.core.data.model.entity.IdGenerator;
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
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * 분석에서 도출한 개별 작업의 선택과 수행 상태를 관리한다.
 */
@Entity
@Table(name = "INQUIRY_PROCESSOR_TASK")
@Comment("문의 처리 개별 작업 및 수행 시간 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InquiryProcessorTask extends BaseEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("개별 작업 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INQUIRY_PROCESSOR_ID", nullable = false)
    @Comment("문의 처리 작업 ID")
    private InquiryProcessor inquiryProcessor;

    @Column(name = "CONTENT", nullable = false, columnDefinition = "TEXT")
    @Comment("작업 내용")
    private String content;

    @Column(name = "SELECTED_YN", nullable = false)
    @Comment("작업 선택 여부")
    private Boolean selectedYn = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 30)
    @Comment("개별 작업 상태: PENDING(대기), RUNNING(실행 중), COMPLETED(완료), FAILED(실패), SKIPPED(미실행)")
    private ProcessorTaskStatus status = ProcessorTaskStatus.PENDING;

    @Column(name = "SORT_ORDER", nullable = false)
    @Comment("작업 정렬 순서")
    private Integer sortOrder;

    @Column(name = "STARTED_AT")
    @Comment("작업 수행 시작 일시")
    private LocalDateTime startedAt;

    @Column(name = "COMPLETED_AT")
    @Comment("작업 수행 종료 일시")
    private LocalDateTime completedAt;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn = true;

    /**
     * 개별 작업 생성
     */
    @Builder
    public InquiryProcessorTask(InquiryProcessor inquiryProcessor, String content, Integer sortOrder) {
        this.inquiryProcessor = inquiryProcessor;
        this.content = content;
        this.sortOrder = sortOrder;
        this.selectedYn = true;
    }

    /**
     * 개별 작업 선택 변경
     */
    public void select(Boolean selectedYn, Integer sortOrder) {
        this.selectedYn = selectedYn;
        this.sortOrder = sortOrder;
    }

    /**
     * 식별자 할당
     */
    @PrePersist
    protected void assignId() {

        // 새 Entity에만 식별자를 부여한다.
        if (id == null) {
            id = IdGenerator.next();
        }
    }
}
