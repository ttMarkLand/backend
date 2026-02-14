package com.example.demo.domain.expert.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QExpertApplicationTeachingArea is a Querydsl query type for ExpertApplicationTeachingArea
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QExpertApplicationTeachingArea extends EntityPathBase<ExpertApplicationTeachingArea> {

    private static final long serialVersionUID = -156485495L;

    public static final QExpertApplicationTeachingArea expertApplicationTeachingArea = new QExpertApplicationTeachingArea("expertApplicationTeachingArea");

    public final StringPath areaCode = createString("areaCode");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final NumberPath<Long> expertApplicationId = createNumber("expertApplicationId", Long.class);

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public QExpertApplicationTeachingArea(String variable) {
        super(ExpertApplicationTeachingArea.class, forVariable(variable));
    }

    public QExpertApplicationTeachingArea(Path<? extends ExpertApplicationTeachingArea> path) {
        super(path.getType(), path.getMetadata());
    }

    public QExpertApplicationTeachingArea(PathMetadata metadata) {
        super(ExpertApplicationTeachingArea.class, metadata);
    }

}

