package com.hr.core.data.model.entity.inquiry;

import com.hr.core.data.dto.CustomUserDetails;
import com.hr.core.data.model.entity.IdGenerator;
import com.hr.core.global.util.AuthUtil;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * 문의 상태와 주요 처리 사건을 시간순으로 보존한다.
 */
@Entity
@Table(name = "INQUIRY_HISTORY")
@Comment("문의 처리 과정 및 변경 이력 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class InquiryHistory {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("문의 이력 ID")
    private Long id;

    @Column(name = "INQUIRY_ID", nullable = false)
    @Comment("문의 ID")
    private Long inquiryId;

    @Column(name = "PROJECT_ID", nullable = false)
    @Comment("프로젝트 ID")
    private Long projectId;

    @Column(name = "CUSTOMER_MANAGER_ID")
    @Comment("고객사 문의 담당자 ID")
    private Long customerManagerId;

    @Column(name = "INQUIRY_CATEGORY_ID")
    @Comment("문의 카테고리 ID")
    private Long inquiryCategoryId;

    @Column(name = "USER_ID")
    @Comment("내부 문의 처리 담당자 ID")
    private Long userId;

    @Column(name = "EXTERNAL_COMMUNITY_ID", length = 125)
    @Comment("외부 시스템 커뮤니티 식별자")
    private String externalCommunityId;

    @Column(name = "TITLE", nullable = false, length = 125)
    @Comment("문의 제목")
    private String title;

    @Column(name = "CONTENT", nullable = false, columnDefinition = "LONGTEXT")
    @Comment("문의 내용")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 30)
    @Comment("문의 상태: RECEIVED(접수 대기), IN_PROGRESS(처리 중), REJECTED(반려), COMPLETED(답변 완료)")
    private InquiryStatus inquiryStatus;

    @Column(name = "REPLY_CONTENT", columnDefinition = "LONGTEXT")
    @Comment("최종 답변 내용")
    private String replyContent;

    @Column(name = "REPLY_USER_ID")
    @Comment("최종 답변 작성자 ID")
    private Long replyUserId;

    @Column(name = "REPLIED_AT")
    @Comment("최종 답변 일시")
    private LocalDateTime repliedAt;

    @Column(name = "COMPLETED_AT")
    @Comment("문의 처리 완료 일시")
    private LocalDateTime completedAt;

    @Column(name = "USE_YN", nullable = false)
    @Comment("문의 사용 여부")
    private Boolean useYn;

    @Column(name = "INQUIRY_PROCESSOR_ID")
    @Comment("문의 처리 작업 ID")
    private Long inquiryProcessorId;

    @Column(name = "HISTORY_TYPE", nullable = false, length = 50)
    @Comment("문의 이력 유형")
    private String historyType;

    @Column(name = "DESCRIPTION", nullable = false, columnDefinition = "TEXT")
    @Comment("문의 이력 상세 내용")
    private String description;

    @Column(name = "CREATED_BY", nullable = false)
    @Comment("이력 등록자 로그인 ID")
    private String createdBy;

    @Column(name = "CREATED_AT", nullable = false)
    @Comment("이력 등록 일시")
    private LocalDateTime createdAt;

    /**
     * 등록 감사값 설정
     */
    @PrePersist
    protected void beforeInsert() {
        CustomUserDetails customUserDetails = AuthUtil.auth();
        this.id = IdGenerator.next();
        this.createdBy = customUserDetails != null ? customUserDetails.getLoginId() : "system";
        this.createdAt = LocalDateTime.now();
    }
}
