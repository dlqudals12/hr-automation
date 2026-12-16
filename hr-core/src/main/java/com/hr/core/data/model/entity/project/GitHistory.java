package com.hr.core.data.model.entity.project;

import com.hr.core.data.model.entity.IdGenerator;
import com.hr.core.data.model.entity.inquiry.InquiryProcessor;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.global.util.AuthUtil;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * Git 작업 당시 설정과 실행 결과를 변경 없이 보존한다.
 */
@Entity
@Table(name = "GIT_HISTORY")
@Comment("Git 저장소별 작업 수행 및 결과 이력 관리")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GitHistory {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("Git 작업 이력 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PROJECT_ID", nullable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    @Comment("프로젝트 ID")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "GIT_REPOSITORY_ID", nullable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    @Comment("Git 저장소 ID")
    private GitRepository gitRepository;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INQUIRY_PROCESSOR_ID", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    @Comment("관련 문의 처리 작업 ID")
    private InquiryProcessor inquiryProcessor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    @Comment("Git 작업 수행자 ID")
    private User user;

    @Column(name = "REPOSITORY_NAME", nullable = false, length = 200)
    @Comment("작업 당시 저장소명")
    private String repositoryName;

    @Column(name = "REPOSITORY_URL", nullable = false, length = 1000)
    @Comment("작업 당시 원격 저장소 주소")
    private String repositoryUrl;

    @Column(name = "LOCAL_PATH", nullable = false, length = 1000)
    @Comment("작업 당시 로컬 저장소 경로")
    private String localPath;

    @Column(name = "DEV_BRANCH", length = 255)
    @Comment("작업 당시 개발 환경 브랜치명")
    private String devBranch;

    @Column(name = "PROD_BRANCH", nullable = false, length = 255)
    @Comment("작업 당시 운영 환경 브랜치명")
    private String prodBranch;

    @Column(name = "ENVIRONMENT_TYPE", length = 30)
    @Comment("작업 대상 환경: DEV, PROD")
    private String environmentType;

    @Column(name = "ACTION_TYPE", nullable = false, length = 30)
    @Comment("Git 작업 유형")
    private String actionType;

    @Column(name = "BEFORE_BRANCH_NAME", length = 255)
    @Comment("작업 수행 전 브랜치명")
    private String beforeBranchName;

    @Column(name = "AFTER_BRANCH_NAME", length = 255)
    @Comment("작업 수행 후 브랜치명")
    private String afterBranchName;

    @Column(name = "BEFORE_COMMIT_HASH", length = 64)
    @Comment("작업 수행 전 커밋 해시")
    private String beforeCommitHash;

    @Column(name = "AFTER_COMMIT_HASH", length = 64)
    @Comment("작업 수행 후 커밋 해시")
    private String afterCommitHash;

    @Column(name = "COMMIT_MESSAGE", columnDefinition = "TEXT")
    @Comment("Git 커밋 메시지")
    private String commitMessage;

    @Column(name = "SUCCESS_YN", nullable = false)
    @Comment("Git 작업 성공 여부")
    private Boolean successYn;

    @Column(name = "EXIT_CODE")
    @Comment("Git 프로세스 종료 코드")
    private Integer exitCode;

    @Column(name = "RESULT_CONTENT", columnDefinition = "LONGTEXT")
    @Comment("Git 작업 수행 결과")
    private String resultContent;

    @Column(name = "ERROR_MESSAGE", columnDefinition = "TEXT")
    @Comment("Git 작업 실패 오류 메시지")
    private String errorMessage;

    @Column(name = "STARTED_AT", nullable = false)
    @Comment("Git 작업 시작 일시")
    private LocalDateTime startedAt;

    @Column(name = "COMPLETED_AT")
    @Comment("Git 작업 종료 일시")
    private LocalDateTime completedAt;

    @Column(name = "CREATED_BY", nullable = false, updatable = false)
    @Comment("이력 등록자 로그인 ID")
    private String createdBy;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    @Comment("이력 등록 일시")
    private LocalDateTime createdAt;

    /**
     * 감사값 설정
     */
    @PrePersist
    protected void prepare() {

        if (id == null) {
            id = IdGenerator.next();
        }

        createdBy = AuthUtil.auth().getLoginId();
        createdAt = LocalDateTime.now();
    }
}
