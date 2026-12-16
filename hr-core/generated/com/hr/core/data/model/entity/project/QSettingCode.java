package com.hr.core.data.model.entity.project;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QSettingCode is a Querydsl query type for SettingCode
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QSettingCode extends EntityPathBase<SettingCode> {

    private static final long serialVersionUID = 1083420846L;

    public static final QSettingCode settingCode1 = new QSettingCode("settingCode1");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final StringPath defaultValue = createString("defaultValue");

    public final StringPath description = createString("description");

    public final BooleanPath encryptYn = createBoolean("encryptYn");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final BooleanPath requiredYn = createBoolean("requiredYn");

    public final StringPath settingCode = createString("settingCode");

    public final StringPath settingName = createString("settingName");

    public final StringPath settingType = createString("settingType");

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final BooleanPath useYn = createBoolean("useYn");

    public final StringPath valueType = createString("valueType");

    public QSettingCode(String variable) {
        super(SettingCode.class, forVariable(variable));
    }

    public QSettingCode(Path<? extends SettingCode> path) {
        super(path.getType(), path.getMetadata());
    }

    public QSettingCode(PathMetadata metadata) {
        super(SettingCode.class, metadata);
    }

}

