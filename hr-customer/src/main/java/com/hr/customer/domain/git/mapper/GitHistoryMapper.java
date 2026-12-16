package com.hr.customer.domain.git.mapper;

import com.hr.core.data.model.entity.project.GitHistory;
import com.hr.core.data.model.entity.project.GitRepository;
import com.hr.core.data.model.entity.user.User;
import com.hr.customer.cli.git.dto.GitCloneResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Git 저장소 설정을 작업 이력 스냅샷으로 복사한다.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface GitHistoryMapper {

    /**
     * Clone 이력 생성
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", source = "repository.project")
    @Mapping(target = "gitRepository", source = "repository")
    @Mapping(target = "inquiryProcessor", ignore = true)
    @Mapping(target = "user", source = "user")
    @Mapping(target = "repositoryName", source = "repository.repositoryName")
    @Mapping(target = "repositoryUrl", source = "repository.repositoryUrl")
    @Mapping(target = "localPath", source = "repository.localPath")
    @Mapping(target = "devBranch", source = "repository.devBranch")
    @Mapping(target = "prodBranch", source = "repository.prodBranch")
    @Mapping(target = "environmentType", source = "environmentType")
    @Mapping(target = "actionType", constant = "CLONE")
    @Mapping(target = "beforeBranchName", ignore = true)
    @Mapping(target = "afterBranchName", source = "result.branch")
    @Mapping(target = "beforeCommitHash", ignore = true)
    @Mapping(target = "afterCommitHash", source = "result.commitHash")
    @Mapping(target = "commitMessage", ignore = true)
    @Mapping(target = "successYn", source = "result.success")
    @Mapping(target = "exitCode", source = "result.exitCode")
    @Mapping(target = "resultContent", expression = "java(result.getSuccess() ? \"Git clone 완료\" : null)")
    @Mapping(target = "errorMessage", source = "result.errorMessage")
    @Mapping(target = "startedAt", source = "result.startedAt")
    @Mapping(target = "completedAt", source = "result.completedAt")
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    GitHistory toHistory(GitRepository repository, User user, String environmentType, GitCloneResult result);
}
