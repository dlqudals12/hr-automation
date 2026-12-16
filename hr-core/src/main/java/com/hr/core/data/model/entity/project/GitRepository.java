package com.hr.core.data.model.entity.project;

import com.hr.core.data.model.entity.BaseEntity;
import com.hr.core.data.model.entity.IdGenerator;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

/**
 * 프로젝트에 등록한 원격 저장소와 로컬 복제 상태를 관리한다.
 */
@Entity
@Table(name = "GIT_REPOSITORY")
@Comment("프로젝트별 Git 저장소 연동 관리")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GitRepository extends BaseEntity {

    @Id
    @Column(name = "ID", nullable = false)
    @Comment("Git 저장소 ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PROJECT_ID", nullable = false)
    @Comment("프로젝트 ID")
    private Project project;

    @Column(name = "REPOSITORY_NAME", nullable = false, length = 200)
    @Comment("Git 저장소명")
    private String repositoryName;

    @Column(name = "REPOSITORY_URL", nullable = false, length = 1000)
    @Comment("원격 Git 저장소 주소")
    private String repositoryUrl;

    @Column(name = "LOCAL_PATH", nullable = false, unique = true, length = 1000)
    @Comment("로컬 Git 저장소 경로")
    private String localPath;

    @Column(name = "DEV_BRANCH", length = 255)
    @Comment("개발 환경 브랜치명")
    private String devBranch;

    @Column(name = "PROD_BRANCH", nullable = false, length = 255)
    @Comment("운영 환경 브랜치명")
    private String prodBranch;

    @Column(name = "CURRENT_BRANCH", length = 255)
    @Comment("현재 로컬 브랜치명")
    private String currentBranch;

    @Column(name = "LAST_COMMIT_HASH", length = 64)
    @Comment("마지막 확인 커밋 해시")
    private String lastCommitHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "SYNC_STATUS", nullable = false, length = 30)
    @Comment("저장소 동기화 상태")
    private GitSyncStatus syncStatus;

    @Column(name = "LAST_SYNCED_AT")
    @Comment("마지막 동기화 성공 일시")
    private LocalDateTime lastSyncedAt;

    @Column(name = "DESCRIPTION", length = 500)
    @Comment("저장소 설명")
    private String description;

    @Column(name = "SORT_ORDER", nullable = false)
    @Comment("정렬 순서")
    private Integer sortOrder;

    @Column(name = "USE_YN", nullable = false)
    @Comment("사용 여부")
    private Boolean useYn;

    /**
     * Git 저장소 등록
     */
    @Builder
    public GitRepository(Project project, String repositoryName, String repositoryUrl, String localPath,
                         String devBranch, String prodBranch, String description, Integer sortOrder) {
        this.project = project;
        this.repositoryName = repositoryName;
        this.repositoryUrl = repositoryUrl;
        this.localPath = localPath;
        this.devBranch = devBranch;
        this.prodBranch = prodBranch;
        this.description = description;
        this.sortOrder = sortOrder == null ? 0 : sortOrder;
        this.syncStatus = GitSyncStatus.NOT_CLONED;
        this.useYn = true;
    }

    /**
     * Git 저장소 설정 수정
     */
    public void update(String repositoryName, String repositoryUrl, String devBranch, String prodBranch,
                       String description, Integer sortOrder) {
        this.repositoryName = repositoryName;
        this.repositoryUrl = repositoryUrl;
        this.devBranch = devBranch;
        this.prodBranch = prodBranch;
        this.description = description;
        this.sortOrder = sortOrder == null ? 0 : sortOrder;
    }

    /**
     * Git 저장소 사용 여부 변경
     */
    public void changeUse(Boolean useYn) {
        this.useYn = useYn;
    }

    /**
     * Clone 시작
     */
    public void startClone() {
        this.syncStatus = GitSyncStatus.CLONING;
    }

    /**
     * Clone 성공
     */
    public void completeClone(String branch, String commitHash, LocalDateTime completedAt) {
        this.currentBranch = branch;
        this.lastCommitHash = commitHash;
        this.lastSyncedAt = completedAt;
        this.syncStatus = GitSyncStatus.CLONED;
    }

    /**
     * Clone 실패
     */
    public void failClone() {
        this.syncStatus = GitSyncStatus.FAILED;
    }

    /**
     * 식별자 할당
     */
    @PrePersist
    protected void assignId() {

        if (id == null) {
            id = IdGenerator.next();
        }
    }
}
