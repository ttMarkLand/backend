package com.example.demo.domain.board.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QPostAtt is a Querydsl query type for PostAtt
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QPostAtt extends EntityPathBase<PostAtt> {

    private static final long serialVersionUID = -921361938L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QPostAtt postAtt = new QPostAtt("postAtt");

    public final com.example.demo.base.entity.QBaseAttEntity _super = new com.example.demo.base.entity.QBaseAttEntity(this);

    //inherited
    public final StringPath checksum = _super.checksum;

    //inherited
    public final StringPath contentType = _super.contentType;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final NumberPath<Long> fileSizeBytes = _super.fileSizeBytes;

    public final StringPath fileUrl = createString("fileUrl");

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final BooleanPath isImage = createBoolean("isImage");

    public final BooleanPath isTemp = createBoolean("isTemp");

    //inherited
    public final StringPath originalFileName = _super.originalFileName;

    public final QPost post;

    public final NumberPath<Long> postId = createNumber("postId", Long.class);

    //inherited
    public final StringPath s3Key = _super.s3Key;

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    //inherited
    public final EnumPath<com.example.demo.base.enums.StorageProvider> storageProvider = _super.storageProvider;

    public QPostAtt(String variable) {
        this(PostAtt.class, forVariable(variable), INITS);
    }

    public QPostAtt(Path<? extends PostAtt> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QPostAtt(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QPostAtt(PathMetadata metadata, PathInits inits) {
        this(PostAtt.class, metadata, inits);
    }

    public QPostAtt(Class<? extends PostAtt> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.post = inits.isInitialized("post") ? new QPost(forProperty("post"), inits.get("post")) : null;
    }

}

