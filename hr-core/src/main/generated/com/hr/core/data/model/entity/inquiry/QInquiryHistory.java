package com.hr.core.data.model.entity.inquiry;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QInquiryHistory is a Querydsl query type for InquiryHistory
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QInquiryHistory extends EntityPathBase<InquiryHistory> {

    private static final long serialVersionUID = -2008928658L;

    public static final QInquiryHistory inquiryHistory = new QInquiryHistory("inquiryHistory");

    public final DateTimePath<java.time.LocalDateTime> completedAt = createDateTime("completedAt", java.time.LocalDateTime.class);

    public final StringPath content = createString("content");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final StringPath createdBy = createString("createdBy");

    public final NumberPath<Long> customerManagerId = createNumber("customerManagerId", Long.class);

    public final StringPath description = createString("description");

    public final StringPath externalCommunityId = createString("externalCommunityId");

    public final StringPath historyType = createString("historyType");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final NumberPath<Long> inquiryCategoryId = createNumber("inquiryCategoryId", Long.class);

    public final NumberPath<Long> inquiryId = createNumber("inquiryId", Long.class);

    public final NumberPath<Long> inquiryProcessorId = createNumber("inquiryProcessorId", Long.class);

    public final EnumPath<InquiryStatus> inquiryStatus = createEnum("inquiryStatus", InquiryStatus.class);

    public final NumberPath<Long> projectId = createNumber("projectId", Long.class);

    public final DateTimePath<java.time.LocalDateTime> repliedAt = createDateTime("repliedAt", java.time.LocalDateTime.class);

    public final StringPath replyContent = createString("replyContent");

    public final NumberPath<Long> replyUserId = createNumber("replyUserId", Long.class);

    public final StringPath title = createString("title");

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public final BooleanPath useYn = createBoolean("useYn");

    public QInquiryHistory(String variable) {
        super(InquiryHistory.class, forVariable(variable));
    }

    public QInquiryHistory(Path<? extends InquiryHistory> path) {
        super(path.getType(), path.getMetadata());
    }

    public QInquiryHistory(PathMetadata metadata) {
        super(InquiryHistory.class, metadata);
    }

}

