package com.example.demo.domain.mentoring.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QMentorApplication is a Querydsl query type for MentorApplication
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMentorApplication extends EntityPathBase<MentorApplication> {

    private static final long serialVersionUID = -1623170719L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QMentorApplication mentorApplication = new QMentorApplication("mentorApplication");

    public final com.example.demo.base.entity.QBaseRequestTimeEntity _super = new com.example.demo.base.entity.QBaseRequestTimeEntity(this);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final com.example.demo.domain.user.entity.QUser processedBy;

    public final NumberPath<Long> processedById = createNumber("processedById", Long.class);

    public final StringPath rejectReason = createString("rejectReason");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> reviewedAt = _super.reviewedAt;

    //inherited
    public final EnumPath<com.example.demo.base.enums.Status> status = _super.status;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> submittedAt = _super.submittedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QMentorApplication(String variable) {
        this(MentorApplication.class, forVariable(variable), INITS);
    }

    public QMentorApplication(Path<? extends MentorApplication> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QMentorApplication(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QMentorApplication(PathMetadata metadata, PathInits inits) {
        this(MentorApplication.class, metadata, inits);
    }

    public QMentorApplication(Class<? extends MentorApplication> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.processedBy = inits.isInitialized("processedBy") ? new com.example.demo.domain.user.entity.QUser(forProperty("processedBy")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

