package com.hr.core.data.model.entity.inquiry;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QInquiryProcessorTaskHistory is a Querydsl query type for InquiryProcessorTaskHistory
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QInquiryProcessorTaskHistory extends EntityPathBase<InquiryProcessorTaskHistory> {

    private static final long serialVersionUID = -2028590141L;

    public static final QInquiryProcessorTaskHistory inquiryProcessorTaskHistory = new QInquiryProcessorTaskHistory("inquiryProcessorTaskHistory");

    public final DateTimePath<java.time.LocalDateTime> completedAt = createDateTime("completedAt", java.time.LocalDateTime.class);

    public final StringPath content = createString("content");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final StringPath createdBy = createString("createdBy");

    public final StringPath description = createString("description");

    public final StringPath historyType = createString("historyType");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final NumberPath<Long> inquiryProcessorId = createNumber("inquiryProcessorId", Long.class);

    public final NumberPath<Long> inquiryProcessorTaskId = createNumber("inquiryProcessorTaskId", Long.class);

    public final BooleanPath selectedYn = createBoolean("selectedYn");

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    public final DateTimePath<java.time.LocalDateTime> startedAt = createDateTime("startedAt", java.time.LocalDateTime.class);

    public final EnumPath<ProcessorTaskStatus> status = createEnum("status", ProcessorTaskStatus.class);

    public final BooleanPath useYn = createBoolean("useYn");

    public QInquiryProcessorTaskHistory(String variable) {
        super(InquiryProcessorTaskHistory.class, forVariable(variable));
    }

    public QInquiryProcessorTaskHistory(Path<? extends InquiryProcessorTaskHistory> path) {
        super(path.getType(), path.getMetadata());
    }

    public QInquiryProcessorTaskHistory(PathMetadata metadata) {
        super(InquiryProcessorTaskHistory.class, metadata);
    }

}

