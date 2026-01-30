package com.example.demo.base.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QBaseRequestTimeEntity is a Querydsl query type for BaseRequestTimeEntity
 */
@Generated("com.querydsl.codegen.DefaultSupertypeSerializer")
public class QBaseRequestTimeEntity extends EntityPathBase<BaseRequestTimeEntity> {

    private static final long serialVersionUID = 991552518L;

    public static final QBaseRequestTimeEntity baseRequestTimeEntity = new QBaseRequestTimeEntity("baseRequestTimeEntity");

    public final QBasePkEntity _super = new QBasePkEntity(this);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final DateTimePath<java.time.LocalDateTime> reviewedAt = createDateTime("reviewedAt", java.time.LocalDateTime.class);

    public final EnumPath<com.example.demo.base.enums.Status> status = createEnum("status", com.example.demo.base.enums.Status.class);

    public final DateTimePath<java.time.LocalDateTime> submittedAt = createDateTime("submittedAt", java.time.LocalDateTime.class);

    public QBaseRequestTimeEntity(String variable) {
        super(BaseRequestTimeEntity.class, forVariable(variable));
    }

    public QBaseRequestTimeEntity(Path<? extends BaseRequestTimeEntity> path) {
        super(path.getType(), path.getMetadata());
    }

    public QBaseRequestTimeEntity(PathMetadata metadata) {
        super(BaseRequestTimeEntity.class, metadata);
    }

}

