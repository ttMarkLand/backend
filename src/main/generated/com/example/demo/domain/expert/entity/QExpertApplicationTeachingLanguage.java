package com.example.demo.domain.expert.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QExpertApplicationTeachingLanguage is a Querydsl query type for ExpertApplicationTeachingLanguage
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QExpertApplicationTeachingLanguage extends EntityPathBase<ExpertApplicationTeachingLanguage> {

    private static final long serialVersionUID = -526082732L;

    public static final QExpertApplicationTeachingLanguage expertApplicationTeachingLanguage = new QExpertApplicationTeachingLanguage("expertApplicationTeachingLanguage");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final NumberPath<Long> expertApplicationId = createNumber("expertApplicationId", Long.class);

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final StringPath languageCode = createString("languageCode");

    public QExpertApplicationTeachingLanguage(String variable) {
        super(ExpertApplicationTeachingLanguage.class, forVariable(variable));
    }

    public QExpertApplicationTeachingLanguage(Path<? extends ExpertApplicationTeachingLanguage> path) {
        super(path.getType(), path.getMetadata());
    }

    public QExpertApplicationTeachingLanguage(PathMetadata metadata) {
        super(ExpertApplicationTeachingLanguage.class, metadata);
    }

}

