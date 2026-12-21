package com.hr.core.data.model.entity.inquiry;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QInquiryAttachment is a Querydsl query type for InquiryAttachment
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QInquiryAttachment extends EntityPathBase<InquiryAttachment> {

    private static final long serialVersionUID = -1538815735L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QInquiryAttachment inquiryAttachment = new QInquiryAttachment("inquiryAttachment");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final com.hr.core.data.model.entity.file.QStoredFile file;

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final QInquiry inquiry;

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final BooleanPath useYn = createBoolean("useYn");

    public QInquiryAttachment(String variable) {
        this(InquiryAttachment.class, forVariable(variable), INITS);
    }

    public QInquiryAttachment(Path<? extends InquiryAttachment> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QInquiryAttachment(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QInquiryAttachment(PathMetadata metadata, PathInits inits) {
        this(InquiryAttachment.class, metadata, inits);
    }

    public QInquiryAttachment(Class<? extends InquiryAttachment> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.file = inits.isInitialized("file") ? new com.hr.core.data.model.entity.file.QStoredFile(forProperty("file")) : null;
        this.inquiry = inits.isInitialized("inquiry") ? new QInquiry(forProperty("inquiry"), inits.get("inquiry")) : null;
    }

}

