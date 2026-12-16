package com.hr.customer.domain.git.dto.response;

import com.hr.core.data.model.entity.project.GitHistory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 저장소별 Git 작업의 결과를 표시한다.
 */
@Getter
@Builder
@Schema(description = "Git 작업 이력 응답")
public class GitHistoryResponse {

    @Schema(description = "이력 ID") private final String id;
    @Schema(description = "저장소 ID") private final String gitRepositoryId;
    @Schema(description = "작업 유형") private final String actionType;
    @Schema(description = "대상 환경") private final String environmentType;
    @Schema(description = "작업 성공 여부") private final Boolean successYn;
    @Schema(description = "작업 후 브랜치") private final String afterBranchName;
    @Schema(description = "작업 후 커밋 해시") private final String afterCommitHash;
    @Schema(description = "종료 코드") private final Integer exitCode;
    @Schema(description = "작업 결과") private final String resultContent;
    @Schema(description = "실패 안내") private final String errorMessage;
    @Schema(description = "시작 일시") private final LocalDateTime startedAt;
    @Schema(description = "종료 일시") private final LocalDateTime completedAt;

    /**
     * Git 작업 이력 응답 변환
     */
    public static GitHistoryResponse from(GitHistory history) {
        return GitHistoryResponse.builder()
                .id(history.getId().toString())
                .gitRepositoryId(history.getGitRepository().getId().toString())
                .actionType(history.getActionType())
                .environmentType(history.getEnvironmentType())
                .successYn(history.getSuccessYn())
                .afterBranchName(history.getAfterBranchName())
                .afterCommitHash(history.getAfterCommitHash())
                .exitCode(history.getExitCode())
                .resultContent(history.getResultContent())
                .errorMessage(history.getErrorMessage())
                .startedAt(history.getStartedAt())
                .completedAt(history.getCompletedAt())
                .build();
    }
}
