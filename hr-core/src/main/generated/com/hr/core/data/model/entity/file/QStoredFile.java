package com.hr.core.data.model.entity.file;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QStoredFile is a Querydsl query type for StoredFile
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QStoredFile extends EntityPathBase<StoredFile> {

    private static final long serialVersionUID = -1426312617L;

    public static final QStoredFile storedFile = new QStoredFile("storedFile");

    public final StringPath contentType = createString("contentType");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final StringPath createdBy = createString("createdBy");

    public final NumberPath<Long> fileSize = createNumber("fileSize", Long.class);

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final StringPath originalFileName = createString("originalFileName");

    public final StringPath storagePath = createString("storagePath");

    public QStoredFile(String variable) {
        super(StoredFile.class, forVariable(variable));
    }

    public QStoredFile(Path<? extends StoredFile> path) {
        super(path.getType(), path.getMetadata());
    }

    public QStoredFile(PathMetadata metadata) {
        super(StoredFile.class, metadata);
    }

}

