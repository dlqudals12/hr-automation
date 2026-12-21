package com.hr.core.data.model.entity.agent;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QAgentInstructionProject is a Querydsl query type for AgentInstructionProject
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAgentInstructionProject extends EntityPathBase<AgentInstructionProject> {

    private static final long serialVersionUID = -717904179L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QAgentInstructionProject agentInstructionProject = new QAgentInstructionProject("agentInstructionProject");

    public final QAgentInstruction agentInstruction;

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final StringPath createdBy = createString("createdBy");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final com.hr.core.data.model.entity.project.QProject project;

    public QAgentInstructionProject(String variable) {
        this(AgentInstructionProject.class, forVariable(variable), INITS);
    }

    public QAgentInstructionProject(Path<? extends AgentInstructionProject> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QAgentInstructionProject(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QAgentInstructionProject(PathMetadata metadata, PathInits inits) {
        this(AgentInstructionProject.class, metadata, inits);
    }

    public QAgentInstructionProject(Class<? extends AgentInstructionProject> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.agentInstruction = inits.isInitialized("agentInstruction") ? new QAgentInstruction(forProperty("agentInstruction"), inits.get("agentInstruction")) : null;
        this.project = inits.isInitialized("project") ? new com.hr.core.data.model.entity.project.QProject(forProperty("project"), inits.get("project")) : null;
    }

}

