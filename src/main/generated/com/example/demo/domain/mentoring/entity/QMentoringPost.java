package com.example.demo.domain.mentoring.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QMentoringPost is a Querydsl query type for MentoringPost
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMentoringPost extends EntityPathBase<MentoringPost> {

    private static final long serialVersionUID = 2109954131L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QMentoringPost mentoringPost = new QMentoringPost("mentoringPost");

    public final com.example.demo.base.entity.QBasePostEntity _super = new com.example.demo.base.entity.QBasePostEntity(this);

    public final NumberPath<Integer> capacity = createNumber("capacity", Integer.class);

    //inherited
    public final StringPath content = _super.content;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final EnumPath<com.example.demo.base.enums.LanguageCode> languageCode = createEnum("languageCode", com.example.demo.base.enums.LanguageCode.class);

    public final NumberPath<Long> mentorId = createNumber("mentorId", Long.class);

    public final DatePath<java.time.LocalDate> programEndDate = createDate("programEndDate", java.time.LocalDate.class);

    public final DatePath<java.time.LocalDate> programStartDate = createDate("programStartDate", java.time.LocalDate.class);

    public final DatePath<java.time.LocalDate> recruitmentEndDate = createDate("recruitmentEndDate", java.time.LocalDate.class);

    public final DatePath<java.time.LocalDate> recruitmentStartDate = createDate("recruitmentStartDate", java.time.LocalDate.class);

    public final NumberPath<Integer> sessionCount = createNumber("sessionCount", Integer.class);

    //inherited
    public final StringPath title = _super.title;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public QMentoringPost(String variable) {
        this(MentoringPost.class, forVariable(variable), INITS);
    }

    public QMentoringPost(Path<? extends MentoringPost> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QMentoringPost(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QMentoringPost(PathMetadata metadata, PathInits inits) {
        this(MentoringPost.class, metadata, inits);
    }

    public QMentoringPost(Class<? extends MentoringPost> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

