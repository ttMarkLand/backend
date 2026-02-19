package com.example.demo.base.attachment.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUploadStagingFile is a Querydsl query type for UploadStagingFile
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUploadStagingFile extends EntityPathBase<UploadStagingFile> {

    private static final long serialVersionUID = -1574275725L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QUploadStagingFile uploadStagingFile = new QUploadStagingFile("uploadStagingFile");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final StringPath checksum = createString("checksum");

    public final StringPath contentType = createString("contentType");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final NumberPath<Integer> durationSec = createNumber("durationSec", Integer.class);

    public final DateTimePath<java.time.LocalDateTime> expiresAt = createDateTime("expiresAt", java.time.LocalDateTime.class);

    public final NumberPath<Long> fileSizeBytes = createNumber("fileSizeBytes", Long.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath originalFileName = createString("originalFileName");

    public final StringPath s3Key = createString("s3Key");

    public final EnumPath<com.example.demo.base.enums.UploadStagingStatus> status = createEnum("status", com.example.demo.base.enums.UploadStagingStatus.class);

    public final EnumPath<com.example.demo.base.enums.StorageProvider> storageProvider = createEnum("storageProvider", com.example.demo.base.enums.StorageProvider.class);

    public final com.example.demo.domain.user.entity.QUser uploadBy;

    public final NumberPath<Long> uploadById = createNumber("uploadById", Long.class);

    public QUploadStagingFile(String variable) {
        this(UploadStagingFile.class, forVariable(variable), INITS);
    }

    public QUploadStagingFile(Path<? extends UploadStagingFile> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QUploadStagingFile(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QUploadStagingFile(PathMetadata metadata, PathInits inits) {
        this(UploadStagingFile.class, metadata, inits);
    }

    public QUploadStagingFile(Class<? extends UploadStagingFile> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.uploadBy = inits.isInitialized("uploadBy") ? new com.example.demo.domain.user.entity.QUser(forProperty("uploadBy")) : null;
    }

}

