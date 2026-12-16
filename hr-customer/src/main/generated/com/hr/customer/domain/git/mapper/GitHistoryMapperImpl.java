package com.hr.customer.domain.git.mapper;

import com.hr.core.data.model.entity.project.GitHistory;
import com.hr.core.data.model.entity.project.GitRepository;
import com.hr.core.data.model.entity.user.User;
import com.hr.customer.cli.git.dto.GitCloneResult;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-16T15:54:23+0900",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (JetBrains s.r.o.)"
)
@Component
public class GitHistoryMapperImpl implements GitHistoryMapper {

    @Override
    public GitHistory toHistory(GitRepository repository, User user, String environmentType, GitCloneResult result) {
        if ( repository == null && user == null && environmentType == null && result == null ) {
            return null;
        }

        GitHistory.GitHistoryBuilder gitHistory = GitHistory.builder();

        if ( repository != null ) {
            gitHistory.project( repository.getProject() );
            gitHistory.gitRepository( repository );
            gitHistory.repositoryName( repository.getRepositoryName() );
            gitHistory.repositoryUrl( repository.getRepositoryUrl() );
            gitHistory.localPath( repository.getLocalPath() );
            gitHistory.devBranch( repository.getDevBranch() );
            gitHistory.prodBranch( repository.getProdBranch() );
        }
        if ( result != null ) {
            gitHistory.afterBranchName( result.getBranch() );
            gitHistory.afterCommitHash( result.getCommitHash() );
            gitHistory.successYn( result.getSuccess() );
            gitHistory.exitCode( result.getExitCode() );
            gitHistory.errorMessage( result.getErrorMessage() );
            gitHistory.startedAt( result.getStartedAt() );
            gitHistory.completedAt( result.getCompletedAt() );
        }
        gitHistory.user( user );
        gitHistory.environmentType( environmentType );
        gitHistory.actionType( "CLONE" );
        gitHistory.resultContent( result.getSuccess() ? "Git clone 완료" : null );

        return gitHistory.build();
    }
}
