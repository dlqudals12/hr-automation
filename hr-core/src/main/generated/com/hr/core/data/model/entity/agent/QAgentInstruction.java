package com.hr.core.data.model.entity.agent;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QAgentInstruction is a Querydsl query type for AgentInstruction
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAgentInstruction extends EntityPathBase<AgentInstruction> {

    private static final long serialVersionUID = 2004034220L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QAgentInstruction agentInstruction = new QAgentInstruction("agentInstruction");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    public final ListPath<AgentInstructionProject, QAgentInstructionProject> appliedProjects = this.<AgentInstructionProject, QAgentInstructionProject>createList("appliedProjects", AgentInstructionProject.class, QAgentInstructionProject.class, PathInits.DIRECT2);

    public final StringPath content = createString("content");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final EnumPath<AgentInstructionOwnerType> ownerType = createEnum("ownerType", AgentInstructionOwnerType.class);

    public final EnumPath<AgentInstructionScopeType> scopeType = createEnum("scopeType", AgentInstructionScopeType.class);

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    public final StringPath title = createString("title");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final com.hr.core.data.model.entity.user.QUser user;

    public final BooleanPath useYn = createBoolean("useYn");

    public QAgentInstruction(String variable) {
        this(AgentInstruction.class, forVariable(variable), INITS);
    }

    public QAgentInstruction(Path<? extends AgentInstruction> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QAgentInstruction(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QAgentInstruction(PathMetadata metadata, PathInits inits) {
        this(AgentInstruction.class, metadata, inits);
    }

    public QAgentInstruction(Class<? extends AgentInstruction> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.user = inits.isInitialized("user") ? new com.hr.core.data.model.entity.user.QUser(forProperty("user"), inits.get("user")) : null;
    }

}

