package com.hr.core.data.model.entity.inquiry;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QInquiryProcessorTask is a Querydsl query type for InquiryProcessorTask
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QInquiryProcessorTask extends EntityPathBase<InquiryProcessorTask> {

    private static final long serialVersionUID = 954227601L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QInquiryProcessorTask inquiryProcessorTask = new QInquiryProcessorTask("inquiryProcessorTask");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    public final DateTimePath<java.time.LocalDateTime> completedAt = createDateTime("completedAt", java.time.LocalDateTime.class);

    public final StringPath content = createString("content");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final QInquiryProcessor inquiryProcessor;

    public final BooleanPath selectedYn = createBoolean("selectedYn");

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    public final DateTimePath<java.time.LocalDateTime> startedAt = createDateTime("startedAt", java.time.LocalDateTime.class);

    public final EnumPath<ProcessorTaskStatus> status = createEnum("status", ProcessorTaskStatus.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final BooleanPath useYn = createBoolean("useYn");

    public QInquiryProcessorTask(String variable) {
        this(InquiryProcessorTask.class, forVariable(variable), INITS);
    }

    public QInquiryProcessorTask(Path<? extends InquiryProcessorTask> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QInquiryProcessorTask(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QInquiryProcessorTask(PathMetadata metadata, PathInits inits) {
        this(InquiryProcessorTask.class, metadata, inits);
    }

    public QInquiryProcessorTask(Class<? extends InquiryProcessorTask> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.inquiryProcessor = inits.isInitialized("inquiryProcessor") ? new QInquiryProcessor(forProperty("inquiryProcessor"), inits.get("inquiryProcessor")) : null;
    }

}

