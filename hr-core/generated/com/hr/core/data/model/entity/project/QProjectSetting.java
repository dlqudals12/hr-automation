package com.hr.core.data.model.entity.project;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QProjectSetting is a Querydsl query type for ProjectSetting
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QProjectSetting extends EntityPathBase<ProjectSetting> {

    private static final long serialVersionUID = -1223031034L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QProjectSetting projectSetting = new QProjectSetting("projectSetting");

    public final com.hr.core.data.model.entity.QBaseEntity _super = new com.hr.core.data.model.entity.QBaseEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final StringPath createdBy = _super.createdBy;

    public final StringPath environmentType = createString("environmentType");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final QProject project;

    public final QSettingCode settingCode;

    public final StringPath settingGroupCode = createString("settingGroupCode");

    public final StringPath settingValue = createString("settingValue");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    //inherited
    public final StringPath updatedBy = _super.updatedBy;

    public final BooleanPath useYn = createBoolean("useYn");

    public QProjectSetting(String variable) {
        this(ProjectSetting.class, forVariable(variable), INITS);
    }

    public QProjectSetting(Path<? extends ProjectSetting> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QProjectSetting(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QProjectSetting(PathMetadata metadata, PathInits inits) {
        this(ProjectSetting.class, metadata, inits);
    }

    public QProjectSetting(Class<? extends ProjectSetting> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.project = inits.isInitialized("project") ? new QProject(forProperty("project"), inits.get("project")) : null;
        this.settingCode = inits.isInitialized("settingCode") ? new QSettingCode(forProperty("settingCode")) : null;
    }

}

