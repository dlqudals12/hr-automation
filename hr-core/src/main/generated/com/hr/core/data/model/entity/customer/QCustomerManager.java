package com.hr.core.data.model.entity.customer;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCustomerManager is a Querydsl query type for CustomerManager
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCustomerManager extends EntityPathBase<CustomerManager> {

    private static final long serialVersionUID = 2115492793L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCustomerManager customerManager = new QCustomerManager("customerManager");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final QCustomer customer;

    public final StringPath departmentName = createString("departmentName");

    public final StringPath description = createString("description");

    public final StringPath email = createString("email");

    public final StringPath externalPid = createString("externalPid");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final StringPath managerName = createString("managerName");

    public final StringPath phoneNumber = createString("phoneNumber");

    public final StringPath positionName = createString("positionName");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final BooleanPath useYn = createBoolean("useYn");

    public QCustomerManager(String variable) {
        this(CustomerManager.class, forVariable(variable), INITS);
    }

    public QCustomerManager(Path<? extends CustomerManager> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCustomerManager(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCustomerManager(PathMetadata metadata, PathInits inits) {
        this(CustomerManager.class, metadata, inits);
    }

    public QCustomerManager(Class<? extends CustomerManager> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.customer = inits.isInitialized("customer") ? new QCustomer(forProperty("customer")) : null;
    }

}

