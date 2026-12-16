package com.hr.core.data.model.entity.inquiry;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QInquiry is a Querydsl query type for Inquiry
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QInquiry extends EntityPathBase<Inquiry> {

    private static final long serialVersionUID = 1201222470L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QInquiry inquiry = new QInquiry("inquiry");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    public final DateTimePath<java.time.LocalDateTime> completedAt = createDateTime("completedAt", java.time.LocalDateTime.class);

    public final StringPath content = createString("content");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final com.hr.core.data.model.entity.customer.QCustomerManager customerManager;

    public final StringPath externalCommunityId = createString("externalCommunityId");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final QInquiryCategory inquiryCategory;

    public final EnumPath<InquiryStatus> inquiryStatus = createEnum("inquiryStatus", InquiryStatus.class);

    public final com.hr.core.data.model.entity.project.QProject project;

    public final DateTimePath<java.time.LocalDateTime> repliedAt = createDateTime("repliedAt", java.time.LocalDateTime.class);

    public final StringPath replyContent = createString("replyContent");

    public final com.hr.core.data.model.entity.user.QUser replyUser;

    public final StringPath title = createString("title");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final com.hr.core.data.model.entity.user.QUser user;

    public final BooleanPath useYn = createBoolean("useYn");

    public QInquiry(String variable) {
        this(Inquiry.class, forVariable(variable), INITS);
    }

    public QInquiry(Path<? extends Inquiry> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QInquiry(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QInquiry(PathMetadata metadata, PathInits inits) {
        this(Inquiry.class, metadata, inits);
    }

    public QInquiry(Class<? extends Inquiry> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.customerManager = inits.isInitialized("customerManager") ? new com.hr.core.data.model.entity.customer.QCustomerManager(forProperty("customerManager"), inits.get("customerManager")) : null;
        this.inquiryCategory = inits.isInitialized("inquiryCategory") ? new QInquiryCategory(forProperty("inquiryCategory"), inits.get("inquiryCategory")) : null;
        this.project = inits.isInitialized("project") ? new com.hr.core.data.model.entity.project.QProject(forProperty("project"), inits.get("project")) : null;
        this.replyUser = inits.isInitialized("replyUser") ? new com.hr.core.data.model.entity.user.QUser(forProperty("replyUser"), inits.get("replyUser")) : null;
        this.user = inits.isInitialized("user") ? new com.hr.core.data.model.entity.user.QUser(forProperty("user"), inits.get("user")) : null;
    }

}

