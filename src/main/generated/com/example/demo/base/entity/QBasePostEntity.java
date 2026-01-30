package com.example.demo.base.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QBasePostEntity is a Querydsl query type for BasePostEntity
 */
@Generated("com.querydsl.codegen.DefaultSupertypeSerializer")
public class QBasePostEntity extends EntityPathBase<BasePostEntity> {

    private static final long serialVersionUID = -2035248260L;

    public static final QBasePostEntity basePostEntity = new QBasePostEntity("basePostEntity");

    public final QBasePkEntity _super = new QBasePkEntity(this);

    public final StringPath content = createString("content");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath title = createString("title");

    public final DateTimePath<java.time.LocalDateTime> updatedAt = createDateTime("updatedAt", java.time.LocalDateTime.class);

    public QBasePostEntity(String variable) {
        super(BasePostEntity.class, forVariable(variable));
    }

    public QBasePostEntity(Path<? extends BasePostEntity> path) {
        super(path.getType(), path.getMetadata());
    }

    public QBasePostEntity(PathMetadata metadata) {
        super(BasePostEntity.class, metadata);
    }

}

