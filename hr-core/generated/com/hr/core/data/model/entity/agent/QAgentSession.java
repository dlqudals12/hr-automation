package com.hr.core.data.model.entity.agent;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QAgentSession is a Querydsl query type for AgentSession
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAgentSession extends EntityPathBase<AgentSession> {

    private static final long serialVersionUID = 1344698292L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QAgentSession agentSession = new QAgentSession("agentSession");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    public final EnumPath<AgentType> agentType = createEnum("agentType", AgentType.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final StringPath externalSessionId = createString("externalSessionId");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final com.hr.core.data.model.entity.inquiry.QInquiryCategory inquiryCategory;

    public final DateTimePath<java.time.LocalDateTime> lastMessageAt = createDateTime("lastMessageAt", java.time.LocalDateTime.class);

    public final com.hr.core.data.model.entity.project.QProject project;

    public final EnumPath<AgentSessionType> sessionType = createEnum("sessionType", AgentSessionType.class);

    public final StringPath status = createString("status");

    public final StringPath title = createString("title");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final BooleanPath useYn = createBoolean("useYn");

    public QAgentSession(String variable) {
        this(AgentSession.class, forVariable(variable), INITS);
    }

    public QAgentSession(Path<? extends AgentSession> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QAgentSession(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QAgentSession(PathMetadata metadata, PathInits inits) {
        this(AgentSession.class, metadata, inits);
    }

    public QAgentSession(Class<? extends AgentSession> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.inquiryCategory = inits.isInitialized("inquiryCategory") ? new com.hr.core.data.model.entity.inquiry.QInquiryCategory(forProperty("inquiryCategory"), inits.get("inquiryCategory")) : null;
        this.project = inits.isInitialized("project") ? new com.hr.core.data.model.entity.project.QProject(forProperty("project"), inits.get("project")) : null;
    }

}

