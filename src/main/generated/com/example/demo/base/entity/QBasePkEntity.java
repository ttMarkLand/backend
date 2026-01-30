package com.example.demo.base.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QBasePkEntity is a Querydsl query type for BasePkEntity
 */
@Generated("com.querydsl.codegen.DefaultSupertypeSerializer")
public class QBasePkEntity extends EntityPathBase<BasePkEntity> {

    private static final long serialVersionUID = -1043055913L;

    public static final QBasePkEntity basePkEntity = new QBasePkEntity("basePkEntity");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public QBasePkEntity(String variable) {
        super(BasePkEntity.class, forVariable(variable));
    }

    public QBasePkEntity(Path<? extends BasePkEntity> path) {
        super(path.getType(), path.getMetadata());
    }

    public QBasePkEntity(PathMetadata metadata) {
        super(BasePkEntity.class, metadata);
    }

}

