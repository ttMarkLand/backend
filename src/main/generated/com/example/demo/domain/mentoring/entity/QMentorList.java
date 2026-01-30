package com.example.demo.domain.mentoring.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QMentorList is a Querydsl query type for MentorList
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMentorList extends EntityPathBase<MentorList> {

    private static final long serialVersionUID = 915690925L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QMentorList mentorList = new QMentorList("mentorList");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public final DateTimePath<java.time.LocalDateTime> verifiedAt = createDateTime("verifiedAt", java.time.LocalDateTime.class);

    public QMentorList(String variable) {
        this(MentorList.class, forVariable(variable), INITS);
    }

    public QMentorList(Path<? extends MentorList> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QMentorList(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QMentorList(PathMetadata metadata, PathInits inits) {
        this(MentorList.class, metadata, inits);
    }

    public QMentorList(Class<? extends MentorList> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

