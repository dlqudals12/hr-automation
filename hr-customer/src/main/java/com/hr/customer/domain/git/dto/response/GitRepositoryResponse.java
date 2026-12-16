package com.hr.customer.domain.git.dto.response;

import com.hr.core.data.model.entity.project.GitRepository;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 프로젝트 Git 저장소 설정과 복제 상태를 표시한다.
 */
@Getter
@Builder
@Schema(description = "Git 저장소 응답")
public class GitRepositoryResponse {

    @Schema(description = "Git 저장소 ID") private final String id;
    @Schema(description = "프로젝트 ID") private final String projectId;
    @Schema(description = "저장소명") private final String repositoryName;
    @Schema(description = "원격 주소") private final String repositoryUrl;
    @Schema(description = "로컬 경로") private final String localPath;
    @Schema(description = "개발 브랜치") private final String devBranch;
    @Schema(description = "운영 브랜치") private final String prodBranch;
    @Schema(description = "현재 브랜치") private final String currentBranch;
    @Schema(description = "마지막 커밋 해시") private final String lastCommitHash;
    @Schema(description = "동기화 상태") private final String syncStatus;
    @Schema(description = "마지막 동기화 일시") private final LocalDateTime lastSyncedAt;
    @Schema(description = "설명") private final String description;
    @Schema(description = "정렬 순서") private final Integer sortOrder;
    @Schema(description = "사용 여부") private final Boolean useYn;

    /**
     * Git 저장소 응답 변환
     */
    public static GitRepositoryResponse from(GitRepository repository) {
        return GitRepositoryResponse.builder()
                .id(repository.getId().toString())
                .projectId(repository.getProject().getId().toString())
                .repositoryName(repository.getRepositoryName())
                .repositoryUrl(repository.getRepositoryUrl())
                .localPath(repository.getLocalPath())
                .devBranch(repository.getDevBranch())
                .prodBranch(repository.getProdBranch())
                .currentBranch(repository.getCurrentBranch())
                .lastCommitHash(repository.getLastCommitHash())
                .syncStatus(repository.getSyncStatus().name())
                .lastSyncedAt(repository.getLastSyncedAt())
                .description(repository.getDescription())
                .sortOrder(repository.getSortOrder())
                .useYn(repository.getUseYn())
                .build();
    }
}
