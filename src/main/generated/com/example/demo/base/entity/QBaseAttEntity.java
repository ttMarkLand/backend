package com.example.demo.base.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QBaseAttEntity is a Querydsl query type for BaseAttEntity
 */
@Generated("com.querydsl.codegen.DefaultSupertypeSerializer")
public class QBaseAttEntity extends EntityPathBase<BaseAttEntity> {

    private static final long serialVersionUID = -543577109L;

    public static final QBaseAttEntity baseAttEntity = new QBaseAttEntity("baseAttEntity");

    public final QBasePkEntity _super = new QBasePkEntity(this);

    public final StringPath checksum = createString("checksum");

    public final StringPath contentType = createString("contentType");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final NumberPath<Long> fileSizeBytes = createNumber("fileSizeBytes", Long.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath originalFileName = createString("originalFileName");

    public final StringPath s3Key = createString("s3Key");

    public final EnumPath<com.example.demo.base.enums.StorageProvider> storageProvider = createEnum("storageProvider", com.example.demo.base.enums.StorageProvider.class);

    public QBaseAttEntity(String variable) {
        super(BaseAttEntity.class, forVariable(variable));
    }

    public QBaseAttEntity(Path<? extends BaseAttEntity> path) {
        super(path.getType(), path.getMetadata());
    }

    public QBaseAttEntity(PathMetadata metadata) {
        super(BaseAttEntity.class, metadata);
    }

}

