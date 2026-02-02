package com.example.demo.domain.mentoring.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QMenteeApplications is a Querydsl query type for MenteeApplications
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMenteeApplications extends EntityPathBase<MenteeApplications> {

    private static final long serialVersionUID = 1501206127L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QMenteeApplications menteeApplications = new QMenteeApplications("menteeApplications");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final EnumPath<com.example.demo.base.enums.CurrentStatus> currentStatus = createEnum("currentStatus", com.example.demo.base.enums.CurrentStatus.class);

    public final EnumPath<com.example.demo.base.enums.MenteeDesiredField> desiredField = createEnum("desiredField", com.example.demo.base.enums.MenteeDesiredField.class);

    public final StringPath goal = createString("goal");

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final QMentoringPost mentoringPost;

    public final NumberPath<Long> mentoringPostId = createNumber("mentoringPostId", Long.class);

    public final EnumPath<com.example.demo.base.enums.Status> status = createEnum("status", com.example.demo.base.enums.Status.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QMenteeApplications(String variable) {
        this(MenteeApplications.class, forVariable(variable), INITS);
    }

    public QMenteeApplications(Path<? extends MenteeApplications> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QMenteeApplications(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QMenteeApplications(PathMetadata metadata, PathInits inits) {
        this(MenteeApplications.class, metadata, inits);
    }

    public QMenteeApplications(Class<? extends MenteeApplications> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.mentoringPost = inits.isInitialized("mentoringPost") ? new QMentoringPost(forProperty("mentoringPost"), inits.get("mentoringPost")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

