package com.hr.core.data.model.entity.inquiry;

import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.global.util.AuthUtil;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * 개별 작업의 등록 시점과 이후 변경 시점의 상태를 보존한다.
 */
@Entity
@Table(name = "INQUIRY_PROCESSOR_TASK_HISTORY")
@Comment("개별 작업 상태 변경 및 수행 이력 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class InquiryProcessorTaskHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    @Comment("개별 작업 이력 ID")
    private Long id;

    @Column(name = "INQUIRY_PROCESSOR_TASK_ID", nullable = false)
    @Comment("개별 작업 ID")
    private Long inquiryProcessorTaskId;

    @Column(name = "INQUIRY_PROCESSOR_ID", nullable = false)
    @Comment("문의 처리 작업 ID")
    private Long inquiryProcessorId;

    @Column(name = "HISTORY_TYPE", length = 50, nullable = false)
    @Comment("작업 이력 유형")
    private String historyType;

    @Column(name = "CONTENT", nullable = false, columnDefinition = "TEXT")
    @Comment("작업 내용")
    private String content;

    @Column(name = "SELECTED_YN", nullable = false)
    @Comment("작업 선택 여부")
    private Boolean selectedYn;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", length = 30, nullable = false)
    @Comment("개별 작업 상태: PENDING(대기), RUNNING(실행 중), COMPLETED(완료), FAILED(실패), SKIPPED(미실행), EXCLUDED_BY_CONDITION(처리 조건으로 제외)")
    private ProcessorTaskStatus status;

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
    @Comment("작업 사용 여부")
    private Boolean useYn;

    @Column(name = "DESCRIPTION", columnDefinition = "TEXT")
    @Comment("작업 변경 사유 또는 실패 설명")
    private String description;

    @Column(name = "CREATED_BY", nullable = false, updatable = false)
    @Comment("이력 등록자 로그인 ID")
    private String createdBy;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    @Comment("이력 등록 일시")
    private LocalDateTime createdAt;

    /**
     * 이력 등록 감사값 설정
     */
    @PrePersist
    protected void beforeInsert() {
        // 작업 등록 이력에는 해당 요청의 로그인 ID와 저장 시각을 기록한다.
        CustomUserDetails userDetails = AuthUtil.auth();
        this.createdBy = userDetails == null ? "system" : userDetails.getLoginId();
        this.createdAt = LocalDateTime.now();
    }
}
