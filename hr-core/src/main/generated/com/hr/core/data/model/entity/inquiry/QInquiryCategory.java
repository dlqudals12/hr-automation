package com.hr.core.data.model.entity.inquiry;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QInquiryCategory is a Querydsl query type for InquiryCategory
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QInquiryCategory extends EntityPathBase<InquiryCategory> {

    private static final long serialVersionUID = -766923164L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QInquiryCategory inquiryCategory = new QInquiryCategory("inquiryCategory");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    public final StringPath categoryCode = createString("categoryCode");

    public final StringPath categoryName = createString("categoryName");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final StringPath description = createString("description");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final NumberPath<Integer> level = createNumber("level", Integer.class);

    public final QInquiryCategory parentInquiryCategory;

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final BooleanPath useYn = createBoolean("useYn");

    public QInquiryCategory(String variable) {
        this(InquiryCategory.class, forVariable(variable), INITS);
    }

    public QInquiryCategory(Path<? extends InquiryCategory> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QInquiryCategory(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QInquiryCategory(PathMetadata metadata, PathInits inits) {
        this(InquiryCategory.class, metadata, inits);
    }

    public QInquiryCategory(Class<? extends InquiryCategory> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.parentInquiryCategory = inits.isInitialized("parentInquiryCategory") ? new QInquiryCategory(forProperty("parentInquiryCategory"), inits.get("parentInquiryCategory")) : null;
    }

}

