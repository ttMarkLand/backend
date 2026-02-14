package com.example.demo.domain.expert.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QExpertAtt is a Querydsl query type for ExpertAtt
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QExpertAtt extends EntityPathBase<ExpertAtt> {

    private static final long serialVersionUID = 4391360L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QExpertAtt expertAtt = new QExpertAtt("expertAtt");

    public final com.example.demo.base.entity.QBaseAttEntity _super = new com.example.demo.base.entity.QBaseAttEntity(this);

    //inherited
    public final StringPath checksum = _super.checksum;

    //inherited
    public final StringPath contentType = _super.contentType;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final QExpertApplication expertApplication;

    public final NumberPath<Long> expertApplicationId = createNumber("expertApplicationId", Long.class);

    //inherited
    public final NumberPath<Long> fileSizeBytes = _super.fileSizeBytes;

    //inherited
    public final NumberPath<Long> id = _super.id;

    //inherited
    public final StringPath originalFileName = _super.originalFileName;

    //inherited
    public final StringPath s3Key = _super.s3Key;

    //inherited
    public final EnumPath<com.example.demo.base.enums.StorageProvider> storageProvider = _super.storageProvider;

    public QExpertAtt(String variable) {
        this(ExpertAtt.class, forVariable(variable), INITS);
    }

    public QExpertAtt(Path<? extends ExpertAtt> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QExpertAtt(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QExpertAtt(PathMetadata metadata, PathInits inits) {
        this(ExpertAtt.class, metadata, inits);
    }

    public QExpertAtt(Class<? extends ExpertAtt> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.expertApplication = inits.isInitialized("expertApplication") ? new QExpertApplication(forProperty("expertApplication"), inits.get("expertApplication")) : null;
    }

}

