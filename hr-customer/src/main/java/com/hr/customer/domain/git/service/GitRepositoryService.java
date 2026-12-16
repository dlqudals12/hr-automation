package com.hr.customer.domain.git.service;

import com.hr.core.data.model.entity.project.GitRepository;
import com.hr.core.data.model.entity.project.GitSyncStatus;
import com.hr.core.data.model.entity.project.Project;
import com.hr.core.data.repository.project.GitHistoryRepository;
import com.hr.core.data.repository.project.GitRepositoryRepository;
import com.hr.core.data.repository.project.ProjectRepository;
import com.hr.core.global.exception.ConflictException;
import com.hr.core.global.exception.DataNotFoundException;
import com.hr.core.global.util.AuthUtil;
import com.hr.customer.cli.git.GitCli;
import com.hr.customer.cli.git.dto.GitCloneResult;
import com.hr.customer.domain.git.dto.GitCloneTarget;
import com.hr.customer.domain.git.dto.request.GitCloneRequest;
import com.hr.customer.domain.git.dto.request.GitRepositoryRequest;
import com.hr.customer.domain.git.dto.request.GitRepositoryUpdateRequest;
import com.hr.customer.domain.git.dto.request.GitRepositoryUseRequest;
import com.hr.customer.domain.git.dto.response.GitHistoryResponse;
import com.hr.customer.domain.git.dto.response.GitRepositoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 프로젝트 Git 저장소 설정과 clone 요청을 관리한다.
 */
@Service
@RequiredArgsConstructor
public class GitRepositoryService {

    private final GitRepositoryRepository gitRepositoryRepository;
    private final GitHistoryRepository gitHistoryRepository;
    private final ProjectRepository projectRepository;
    private final GitCloneStateService gitCloneStateService;
    private final GitCli gitCli;

    /**
     * 프로젝트 Git 저장소 목록 조회
     */
    @Transactional(readOnly = true)
    public List<GitRepositoryResponse> repositories(Long projectId) {
        projectRepository.findById(projectId).orElseThrow(DataNotFoundException::new);
        return gitRepositoryRepository.findByProject_IdOrderBySortOrderAscIdAsc(projectId)
                .stream().map(GitRepositoryResponse::from).toList();
    }

    /**
     * 프로젝트 Git 저장소 조회
     */
    @Transactional(readOnly = true)
    public GitRepositoryResponse repository(Long projectId, Long repositoryId) {
        GitRepository repository = gitRepositoryRepository.findByIdAndProject_Id(repositoryId, projectId)
                .orElseThrow(DataNotFoundException::new);
        return GitRepositoryResponse.from(repository);
    }

    /**
     * 저장소별 Git 작업 이력 조회
     */
    @Transactional(readOnly = true)
    public List<GitHistoryResponse> histories(Long projectId, Long repositoryId) {
        gitRepositoryRepository.findByIdAndProject_Id(repositoryId, projectId)
                .orElseThrow(DataNotFoundException::new);
        return gitHistoryRepository.findByGitRepository_IdOrderByStartedAtDescIdDesc(repositoryId)
                .stream().map(GitHistoryResponse::from).toList();
    }

    /**
     * 프로젝트 Git 저장소 등록
     */
    @Transactional
    public void register(GitRepositoryRequest request) {
        Project project = projectRepository.findById(request.getProjectId()).filter(Project::getUseYn)
                .orElseThrow(DataNotFoundException::new);
        gitCli.validateRemote(request.getRepositoryUrl());
        gitCli.validateBranch(request.getProdBranch());

        if (request.getDevBranch() != null && !request.getDevBranch().isBlank()) {
            gitCli.validateBranch(request.getDevBranch());
        }

        gitRepositoryRepository.save(GitRepository.builder()
                .project(project)
                .repositoryName(request.getRepositoryName())
                .repositoryUrl(request.getRepositoryUrl())
                .localPath(request.getRepositoryUrl())
                .devBranch(request.getDevBranch())
                .prodBranch(request.getProdBranch())
                .description(request.getDescription())
                .sortOrder(request.getSortOrder())
                .build());
    }

    /**
     * 프로젝트 Git 저장소 수정
     */
    @Transactional
    public void update(GitRepositoryUpdateRequest request) {
        GitRepository repository = gitRepositoryRepository.findByIdAndProject_Id(request.getId(), request.getProjectId())
                .orElseThrow(DataNotFoundException::new);

        // 이미 복제한 로컬 폴더와 원격·브랜치 설정이 어긋나지 않게 한다.
        if (repository.getSyncStatus() != GitSyncStatus.NOT_CLONED
                && repository.getSyncStatus() != GitSyncStatus.FAILED) {
            throw new ConflictException("복제된 Git 저장소의 설정은 변경할 수 없음");
        }

        gitCli.validateRemote(request.getRepositoryUrl());
        gitCli.validateBranch(request.getProdBranch());

        if (request.getDevBranch() != null && !request.getDevBranch().isBlank()) {
            gitCli.validateBranch(request.getDevBranch());
        }

        repository.update(request.getRepositoryName(), request.getRepositoryUrl(), request.getDevBranch(),
                request.getProdBranch(), request.getDescription(), request.getSortOrder());
    }

    /**
     * Git 저장소 사용 여부 변경
     */
    @Transactional
    public void use(GitRepositoryUseRequest request) {
        GitRepository repository = gitRepositoryRepository.findByIdAndProject_Id(request.getId(), request.getProjectId())
                .orElseThrow(DataNotFoundException::new);

        if (repository.getSyncStatus() == GitSyncStatus.CLONING) {
            throw new ConflictException("복제 중인 Git 저장소의 사용 상태는 변경할 수 없음");
        }

        repository.changeUse(request.getUseYn());
    }

    /**
     * Git 저장소 복제
     */
    public void cloneRepository(GitCloneRequest request) {
        // 일회용 인증값의 조합과 원격 주소를 DB 상태 변경 전에 확인한다.
        gitCli.validateCredential(request.getUsername(), request.getPassword(),
                gitRepositoryRepository.findByIdAndProject_Id(request.getGitRepositoryId(), request.getProjectId())
                        .orElseThrow(DataNotFoundException::new).getRepositoryUrl());

        Long userId = AuthUtil.auth().getId();
        GitCloneTarget target = gitCloneStateService.start(request.getGitRepositoryId(),
                request.getProjectId(), request.getEnvironmentType());
        GitCloneResult result;

        try {
            result = gitCli.cloneRepository(target.getRepositoryUrl(), target.getLocalPath(), target.getBranch(),
                    request.getUsername(), request.getPassword());
        } catch (RuntimeException exception) {
            GitCloneResult failed = GitCloneResult.builder().success(false).errorMessage("Git clone 실행 실패")
                    .startedAt(java.time.LocalDateTime.now()).completedAt(java.time.LocalDateTime.now()).build();
            gitCloneStateService.finish(target, userId, failed);
            throw exception;
        }

        gitCloneStateService.finish(target, userId, result);

        if (!result.getSuccess()) {
            throw new ConflictException(result.getErrorMessage());
        }
    }

}
