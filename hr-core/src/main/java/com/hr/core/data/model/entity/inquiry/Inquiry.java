package com.hr.core.data.model.entity.inquiry;

import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import com.hr.core.data.model.entity.project.Project;
import com.hr.core.data.model.entity.customer.CustomerManager;
import com.hr.core.data.model.entity.user.User;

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
 * 문의 원문과 접수·반려·답변 완료 상태를 관리한다.
 */
@Entity
@Table(name = "INQUIRY")
@Comment("문의 기본정보 및 처리 상태 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inquiry extends BaseEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("문의 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PROJECT_ID", nullable = false)
    @Comment("프로젝트 ID")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CUSTOMER_MANAGER_ID")
    @Comment("고객사 문의 담당자 ID")
    private CustomerManager customerManager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INQUIRY_CATEGORY_ID")
    @Comment("문의 카테고리 ID")
    private InquiryCategory inquiryCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID")
    @Comment("내부 문의 처리 담당자 ID")
    private User user;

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
    private InquiryStatus inquiryStatus = InquiryStatus.RECEIVED;

    @Column(name = "REPLY_CONTENT", columnDefinition = "LONGTEXT")
    @Comment("최종 답변 내용")
    private String replyContent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "REPLY_USER_ID")
    @Comment("최종 답변 작성자 ID")
    private User replyUser;

    @Column(name = "REPLIED_AT")
    @Comment("최종 답변 일시")
    private LocalDateTime repliedAt;

    @Column(name = "COMPLETED_AT")
    @Comment("문의 처리 완료 일시")
    private LocalDateTime completedAt;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn = true;

    /**
     * 문의 생성
     */
    @Builder
    public Inquiry(Project project, CustomerManager customerManager, InquiryCategory inquiryCategory, User user,
                   String externalCommunityId, String title, String content) {
        this.project = project;
        this.customerManager = customerManager;
        this.inquiryCategory = inquiryCategory;
        this.user = user;
        this.externalCommunityId = externalCommunityId;
        this.title = title;
        this.content = content;
    }

    /**
     * 문의 수정
     */
    public void update(InquiryCategory inquiryCategory, User user, String title, String content) {
        this.inquiryCategory = inquiryCategory;
        this.user = user;
        this.title = title;
        this.content = content;
    }

    /**
     * 문의 상태 변경
     */
    public void changeStatus(InquiryStatus status) {
        this.inquiryStatus = status;
    }

    /**
     * 문의 카테고리 판정
     */
    public void classify(InquiryCategory inquiryCategory) {
        this.inquiryCategory = inquiryCategory;
    }

    /**
     * 문의 답변 완료
     */
    public void complete(String replyContent, User replyUser, LocalDateTime completedAt) {
        this.replyContent = replyContent;
        this.replyUser = replyUser;
        this.repliedAt = completedAt;
        this.completedAt = completedAt;
        this.inquiryStatus = InquiryStatus.COMPLETED;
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
