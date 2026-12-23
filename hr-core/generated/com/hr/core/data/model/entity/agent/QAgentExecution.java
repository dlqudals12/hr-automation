package com.hr.core.data.model.entity.agent;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QAgentExecution is a Querydsl query type for AgentExecution
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAgentExecution extends EntityPathBase<AgentExecution> {

    private static final long serialVersionUID = 2066100406L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QAgentExecution agentExecution = new QAgentExecution("agentExecution");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    public final QAgentAccount agentAccount;

    public final QAgentSession agentSession;

    public final NumberPath<Long> cachedInputTokens = createNumber("cachedInputTokens", Long.class);

    public final DateTimePath<java.time.LocalDateTime> completedAt = createDateTime("completedAt", java.time.LocalDateTime.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final NumberPath<Long> durationSeconds = createNumber("durationSeconds", Long.class);

    public final StringPath errorCode = createString("errorCode");

    public final StringPath errorMessage = createString("errorMessage");

    public final StringPath executionType = createString("executionType");

    public final NumberPath<Integer> exitCode = createNumber("exitCode", Integer.class);

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final NumberPath<Long> inputTokens = createNumber("inputTokens", Long.class);

    public final com.hr.core.data.model.entity.inquiry.QInquiryProcessor inquiryProcessor;

    public final StringPath model = createString("model");

    public final NumberPath<Long> outputTokens = createNumber("outputTokens", Long.class);

    public final StringPath reasoningEffort = createString("reasoningEffort");

    public final DateTimePath<java.time.LocalDateTime> startedAt = createDateTime("startedAt", java.time.LocalDateTime.class);

    public final StringPath status = createString("status");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final com.hr.core.data.model.entity.user.QUser user;

    public QAgentExecution(String variable) {
        this(AgentExecution.class, forVariable(variable), INITS);
    }

    public QAgentExecution(Path<? extends AgentExecution> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QAgentExecution(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QAgentExecution(PathMetadata metadata, PathInits inits) {
        this(AgentExecution.class, metadata, inits);
    }

    public QAgentExecution(Class<? extends AgentExecution> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.agentAccount = inits.isInitialized("agentAccount") ? new QAgentAccount(forProperty("agentAccount"), inits.get("agentAccount")) : null;
        this.agentSession = inits.isInitialized("agentSession") ? new QAgentSession(forProperty("agentSession"), inits.get("agentSession")) : null;
        this.inquiryProcessor = inits.isInitialized("inquiryProcessor") ? new com.hr.core.data.model.entity.inquiry.QInquiryProcessor(forProperty("inquiryProcessor"), inits.get("inquiryProcessor")) : null;
        this.user = inits.isInitialized("user") ? new com.hr.core.data.model.entity.user.QUser(forProperty("user"), inits.get("user")) : null;
    }

}

