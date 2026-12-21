package com.hr.core.data.model.entity.agent;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QAgentSessionMessageFile is a Querydsl query type for AgentSessionMessageFile
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAgentSessionMessageFile extends EntityPathBase<AgentSessionMessageFile> {

    private static final long serialVersionUID = 1748641231L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QAgentSessionMessageFile agentSessionMessageFile = new QAgentSessionMessageFile("agentSessionMessageFile");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    public final QAgentSessionMessage agentSessionMessage;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final com.hr.core.data.model.entity.file.QStoredFile file;

    public final NumberPath<Long> id = createNumber("id", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public QAgentSessionMessageFile(String variable) {
        this(AgentSessionMessageFile.class, forVariable(variable), INITS);
    }

    public QAgentSessionMessageFile(Path<? extends AgentSessionMessageFile> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QAgentSessionMessageFile(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QAgentSessionMessageFile(PathMetadata metadata, PathInits inits) {
        this(AgentSessionMessageFile.class, metadata, inits);
    }

    public QAgentSessionMessageFile(Class<? extends AgentSessionMessageFile> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.agentSessionMessage = inits.isInitialized("agentSessionMessage") ? new QAgentSessionMessage(forProperty("agentSessionMessage"), inits.get("agentSessionMessage")) : null;
        this.file = inits.isInitialized("file") ? new com.hr.core.data.model.entity.file.QStoredFile(forProperty("file")) : null;
    }

}

