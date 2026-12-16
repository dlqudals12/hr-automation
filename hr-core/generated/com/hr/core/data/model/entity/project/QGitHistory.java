package com.hr.core.data.model.entity.project;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QGitHistory is a Querydsl query type for GitHistory
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QGitHistory extends EntityPathBase<GitHistory> {

    private static final long serialVersionUID = 1977345521L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QGitHistory gitHistory = new QGitHistory("gitHistory");

    public final StringPath actionType = createString("actionType");

    public final StringPath afterBranchName = createString("afterBranchName");

    public final StringPath afterCommitHash = createString("afterCommitHash");

    public final StringPath beforeBranchName = createString("beforeBranchName");

    public final StringPath beforeCommitHash = createString("beforeCommitHash");

    public final StringPath commitMessage = createString("commitMessage");

    public final DateTimePath<java.time.LocalDateTime> completedAt = createDateTime("completedAt", java.time.LocalDateTime.class);

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final StringPath createdBy = createString("createdBy");

    public final StringPath devBranch = createString("devBranch");

    public final StringPath environmentType = createString("environmentType");

    public final StringPath errorMessage = createString("errorMessage");

    public final NumberPath<Integer> exitCode = createNumber("exitCode", Integer.class);

    public final QGitRepository gitRepository;

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final com.hr.core.data.model.entity.inquiry.QInquiryProcessor inquiryProcessor;

    public final StringPath localPath = createString("localPath");

    public final StringPath prodBranch = createString("prodBranch");

    public final QProject project;

    public final StringPath repositoryName = createString("repositoryName");

    public final StringPath repositoryUrl = createString("repositoryUrl");

    public final StringPath resultContent = createString("resultContent");

    public final DateTimePath<java.time.LocalDateTime> startedAt = createDateTime("startedAt", java.time.LocalDateTime.class);

    public final BooleanPath successYn = createBoolean("successYn");

    public final com.hr.core.data.model.entity.user.QUser user;

    public QGitHistory(String variable) {
        this(GitHistory.class, forVariable(variable), INITS);
    }

    public QGitHistory(Path<? extends GitHistory> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QGitHistory(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QGitHistory(PathMetadata metadata, PathInits inits) {
        this(GitHistory.class, metadata, inits);
    }

    public QGitHistory(Class<? extends GitHistory> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.gitRepository = inits.isInitialized("gitRepository") ? new QGitRepository(forProperty("gitRepository"), inits.get("gitRepository")) : null;
        this.inquiryProcessor = inits.isInitialized("inquiryProcessor") ? new com.hr.core.data.model.entity.inquiry.QInquiryProcessor(forProperty("inquiryProcessor"), inits.get("inquiryProcessor")) : null;
        this.project = inits.isInitialized("project") ? new QProject(forProperty("project"), inits.get("project")) : null;
        this.user = inits.isInitialized("user") ? new com.hr.core.data.model.entity.user.QUser(forProperty("user"), inits.get("user")) : null;
    }

}

