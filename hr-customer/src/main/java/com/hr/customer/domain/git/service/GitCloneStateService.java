package com.hr.customer.domain.git.service;

import com.hr.core.data.model.entity.agent.AgentSession;
import com.hr.core.data.model.entity.agent.AgentSessionType;
import com.hr.core.data.model.entity.project.GitRepository;
import com.hr.core.data.model.entity.project.GitSyncStatus;
import com.hr.core.data.model.entity.user.User;
import com.hr.core.data.repository.agent.AgentSessionRepository;
import com.hr.core.data.repository.project.GitHistoryRepository;
import com.hr.core.data.repository.project.GitRepositoryRepository;
import com.hr.core.data.repository.user.UserRepository;
import com.hr.core.global.exception.BadRequestException;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.customer.cli.git.GitCli;
import com.hr.customer.cli.git.dto.GitCloneResult;
import com.hr.customer.domain.git.dto.GitCloneTarget;
import com.hr.customer.domain.git.mapper.GitHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Git clone 전후의 상태와 이력을 독립 트랜잭션으로 저장한다.
 */
@Service
@RequiredArgsConstructor
public class GitCloneStateService {

    private final GitRepositoryRepository gitRepositoryRepository;
    private final GitHistoryRepository gitHistoryRepository;
    private final AgentSessionRepository agentSessionRepository;
    private final UserRepository userRepository;
    private final GitHistoryMapper gitHistoryMapper;
    private final GitCli gitCli;

    /**
     * Clone 시작 상태 저장
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public GitCloneTarget start(Long repositoryId, Long projectId, String environmentType) {
        // 같은 저장소의 동시 clone을 막는다.
        GitRepository repository = gitRepositoryRepository.findForUpdateById(repositoryId)
                .orElseThrow(DataNotFoundException::new);

        if (!repository.getProject().getId().equals(projectId) || !repository.getUseYn()
                || !repository.getProject().getUseYn()) {
            throw new DataNotFoundException();
        }

        if (repository.getSyncStatus() != GitSyncStatus.NOT_CLONED
                && repository.getSyncStatus() != GitSyncStatus.FAILED) {
            throw new ConflictException("이미 복제했거나 복제 중인 저장소");
        }

        String branch = switch (environmentType) {
            case "DEV" -> repository.getDevBranch();
            case "PROD" -> repository.getProdBranch();
            default -> throw new BadRequestException("지원하지 않는 Git 작업 환경");
        };

        if (branch == null || branch.isBlank()) {
            throw new BadRequestException("선택한 환경의 Git 브랜치가 없음");
        }

        // 복제 시점의 저장소명을 폴더명으로 확정한다.
        String localPath = gitCli.localPath(repository.getRepositoryName());

        // 복제 상태와 실제 저장 위치를 함께 기록한다.
        repository.startClone(localPath);

        return GitCloneTarget.builder()
                .gitRepositoryId(repository.getId())
                .repositoryUrl(repository.getRepositoryUrl())
                .localPath(localPath)
                .branch(branch)
                .environmentType(environmentType)
                .build();
    }

    /**
     * Clone 결과와 작업 이력 저장
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void finish(GitCloneTarget target, Long userId, GitCloneResult result) {
        GitRepository repository = gitRepositoryRepository.findForUpdateById(target.getGitRepositoryId())
                .orElseThrow(DataNotFoundException::new);
        User user = userRepository.findById(userId).orElseThrow(DataNotFoundException::new);

        if (repository.getSyncStatus() != GitSyncStatus.CLONING) {
            throw new ConflictException("Git clone 상태가 변경됨");
        }

        if (result.getSuccess()) {
            repository.completeClone(result.getBranch(), result.getCommitHash(), result.getCompletedAt());

            // 프로젝트 공통 분석 세션은 프로젝트당 하나만 준비한다.
            if (agentSessionRepository.findFirstByProject_IdAndSessionTypeAndUseYnTrueOrderByIdDesc(
                    repository.getProject().getId(), AgentSessionType.PROJECT_CATEGORY_ANALYSIS).isEmpty()) {
                agentSessionRepository.save(AgentSession.builder()
                        .project(repository.getProject())
                        .title("프로젝트 카테고리 분석")
                        .sessionType(AgentSessionType.PROJECT_CATEGORY_ANALYSIS)
                        .build());
            }
        } else {
            repository.failClone();
        }

        gitHistoryRepository.save(gitHistoryMapper.toHistory(repository, user, target.getEnvironmentType(), result));
    }
}
