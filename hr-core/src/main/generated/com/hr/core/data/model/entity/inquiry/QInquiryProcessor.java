package com.hr.core.data.model.entity.inquiry;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QInquiryProcessor is a Querydsl query type for InquiryProcessor
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QInquiryProcessor extends EntityPathBase<InquiryProcessor> {

    private static final long serialVersionUID = -665417748L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QInquiryProcessor inquiryProcessor = new QInquiryProcessor("inquiryProcessor");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    public final com.hr.core.data.model.entity.agent.QAgentSession agentSession;

    public final StringPath analysisFailureReason = createString("analysisFailureReason");

    public final DateTimePath<java.time.LocalDateTime> completedAt = createDateTime("completedAt", java.time.LocalDateTime.class);

    public final ListPath<String, StringPath> conditions = this.<String, StringPath>createList("conditions", String.class, StringPath.class, PathInits.DIRECT2);

    public final StringPath content = createString("content");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final QInquiry inquiry;

    public final StringPath pushStatus = createString("pushStatus");

    public final StringPath resultContent = createString("resultContent");

    public final DateTimePath<java.time.LocalDateTime> startedAt = createDateTime("startedAt", java.time.LocalDateTime.class);

    public final EnumPath<ProcessorStatus> status = createEnum("status", ProcessorStatus.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final com.hr.core.data.model.entity.user.QUser user;

    public final NumberPath<Integer> workNo = createNumber("workNo", Integer.class);

    public QInquiryProcessor(String variable) {
        this(InquiryProcessor.class, forVariable(variable), INITS);
    }

    public QInquiryProcessor(Path<? extends InquiryProcessor> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QInquiryProcessor(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QInquiryProcessor(PathMetadata metadata, PathInits inits) {
        this(InquiryProcessor.class, metadata, inits);
    }

    public QInquiryProcessor(Class<? extends InquiryProcessor> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.agentSession = inits.isInitialized("agentSession") ? new com.hr.core.data.model.entity.agent.QAgentSession(forProperty("agentSession"), inits.get("agentSession")) : null;
        this.inquiry = inits.isInitialized("inquiry") ? new QInquiry(forProperty("inquiry"), inits.get("inquiry")) : null;
        this.user = inits.isInitialized("user") ? new com.hr.core.data.model.entity.user.QUser(forProperty("user"), inits.get("user")) : null;
    }

}

