package com.hr.core.data.model.entity.project;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QGitRepository is a Querydsl query type for GitRepository
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QGitRepository extends EntityPathBase<GitRepository> {

    private static final long serialVersionUID = 1623818445L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QGitRepository gitRepository = new QGitRepository("gitRepository");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final StringPath currentBranch = createString("currentBranch");

    public final StringPath description = createString("description");

    public final StringPath devBranch = createString("devBranch");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final StringPath lastCommitHash = createString("lastCommitHash");

    public final DateTimePath<java.time.LocalDateTime> lastSyncedAt = createDateTime("lastSyncedAt", java.time.LocalDateTime.class);

    public final StringPath localPath = createString("localPath");

    public final StringPath prodBranch = createString("prodBranch");

    public final QProject project;

    public final StringPath repositoryName = createString("repositoryName");

    public final StringPath repositoryUrl = createString("repositoryUrl");

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    public final EnumPath<GitSyncStatus> syncStatus = createEnum("syncStatus", GitSyncStatus.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final BooleanPath useYn = createBoolean("useYn");

    public QGitRepository(String variable) {
        this(GitRepository.class, forVariable(variable), INITS);
    }

    public QGitRepository(Path<? extends GitRepository> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QGitRepository(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QGitRepository(PathMetadata metadata, PathInits inits) {
        this(GitRepository.class, metadata, inits);
    }

    public QGitRepository(Class<? extends GitRepository> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.project = inits.isInitialized("project") ? new QProject(forProperty("project"), inits.get("project")) : null;
    }

}

