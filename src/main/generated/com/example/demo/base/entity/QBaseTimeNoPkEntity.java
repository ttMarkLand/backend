package com.example.demo.base.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QBaseTimeNoPkEntity is a Querydsl query type for BaseTimeNoPkEntity
 */
@Generated("com.querydsl.codegen.DefaultSupertypeSerializer")
public class QBaseTimeNoPkEntity extends EntityPathBase<BaseTimeNoPkEntity> {

    private static final long serialVersionUID = 2117744549L;

    public static final QBaseTimeNoPkEntity baseTimeNoPkEntity = new QBaseTimeNoPkEntity("baseTimeNoPkEntity");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final DateTimePath<java.time.LocalDateTime> updatedAt = createDateTime("updatedAt", java.time.LocalDateTime.class);

    public QBaseTimeNoPkEntity(String variable) {
        super(BaseTimeNoPkEntity.class, forVariable(variable));
    }

    public QBaseTimeNoPkEntity(Path<? extends BaseTimeNoPkEntity> path) {
        super(path.getType(), path.getMetadata());
    }

    public QBaseTimeNoPkEntity(PathMetadata metadata) {
        super(BaseTimeNoPkEntity.class, metadata);
    }

}

