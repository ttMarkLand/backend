package com.example.demo.base.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QBaseTagEntity is a Querydsl query type for BaseTagEntity
 */
@Generated("com.querydsl.codegen.DefaultSupertypeSerializer")
public class QBaseTagEntity extends EntityPathBase<BaseTagEntity> {

    private static final long serialVersionUID = 2068222500L;

    public static final QBaseTagEntity baseTagEntity = new QBaseTagEntity("baseTagEntity");

    public final NumberPath<Long> postId = createNumber("postId", Long.class);

    public final NumberPath<Long> tagId = createNumber("tagId", Long.class);

    public QBaseTagEntity(String variable) {
        super(BaseTagEntity.class, forVariable(variable));
    }

    public QBaseTagEntity(Path<? extends BaseTagEntity> path) {
        super(path.getType(), path.getMetadata());
    }

    public QBaseTagEntity(PathMetadata metadata) {
        super(BaseTagEntity.class, metadata);
    }

}

