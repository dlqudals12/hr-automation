package com.hr.core.data.model.entity.agent;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QAgentSessionMessage is a Querydsl query type for AgentSessionMessage
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAgentSessionMessage extends EntityPathBase<AgentSessionMessage> {

    private static final long serialVersionUID = -1418932813L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QAgentSessionMessage agentSessionMessage = new QAgentSessionMessage("agentSessionMessage");

    public final QAgentExecution agentExecution;

    public final QAgentSession agentSession;

    public final NumberPath<Long> cachedInputTokens = createNumber("cachedInputTokens", Long.class);

    public final DateTimePath<java.time.LocalDateTime> completedAt = createDateTime("completedAt", java.time.LocalDateTime.class);

    public final StringPath content = createString("content");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final StringPath createdBy = createString("createdBy");

    public final NumberPath<Long> durationSeconds = createNumber("durationSeconds", Long.class);

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final NumberPath<Long> inputTokens = createNumber("inputTokens", Long.class);

    public final StringPath messageType = createString("messageType");

    public final NumberPath<Long> outputTokens = createNumber("outputTokens", Long.class);

    public final StringPath role = createString("role");

    public final DateTimePath<java.time.LocalDateTime> startedAt = createDateTime("startedAt", java.time.LocalDateTime.class);

    public final StringPath structuredData = createString("structuredData");

    public QAgentSessionMessage(String variable) {
        this(AgentSessionMessage.class, forVariable(variable), INITS);
    }

    public QAgentSessionMessage(Path<? extends AgentSessionMessage> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QAgentSessionMessage(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QAgentSessionMessage(PathMetadata metadata, PathInits inits) {
        this(AgentSessionMessage.class, metadata, inits);
    }

    public QAgentSessionMessage(Class<? extends AgentSessionMessage> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.agentExecution = inits.isInitialized("agentExecution") ? new QAgentExecution(forProperty("agentExecution"), inits.get("agentExecution")) : null;
        this.agentSession = inits.isInitialized("agentSession") ? new QAgentSession(forProperty("agentSession"), inits.get("agentSession")) : null;
    }

}

