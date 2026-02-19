package com.example.demo.domain.user.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserReport is a Querydsl query type for UserReport
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserReport extends EntityPathBase<UserReport> {

    private static final long serialVersionUID = -1618326601L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QUserReport userReport = new QUserReport("userReport");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final NumberPath<Long> actionRefId = createNumber("actionRefId", Long.class);

    public final StringPath actionType = createString("actionType");

    public final StringPath adminMemo = createString("adminMemo");

    public final com.example.demo.domain.course.entity.QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final StringPath createdIp = createString("createdIp");

    public final StringPath dedupeKey = createString("dedupeKey");

    public final StringPath description = createString("description");

    public final DateTimePath<java.time.LocalDateTime> handledAt = createDateTime("handledAt", java.time.LocalDateTime.class);

    public final NumberPath<Long> handledByAdminId = createNumber("handledByAdminId", Long.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final BooleanPath policyAgreed = createBoolean("policyAgreed");

    public final DateTimePath<java.time.LocalDateTime> policyAgreedAt = createDateTime("policyAgreedAt", java.time.LocalDateTime.class);

    public final com.example.demo.domain.board.entity.QPost post;

    public final NumberPath<Long> postId = createNumber("postId", Long.class);

    public final StringPath reason = createString("reason");

    public final StringPath reasonDetail = createString("reasonDetail");

    public final QUser reporter;

    public final NumberPath<Long> reporterId = createNumber("reporterId", Long.class);

    public final StringPath status = createString("status");

    public final QUser target;

    public final NumberPath<Long> targetId = createNumber("targetId", Long.class);

    public final StringPath userAgent = createString("userAgent");

    public QUserReport(String variable) {
        this(UserReport.class, forVariable(variable), INITS);
    }

    public QUserReport(Path<? extends UserReport> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QUserReport(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QUserReport(PathMetadata metadata, PathInits inits) {
        this(UserReport.class, metadata, inits);
    }

    public QUserReport(Class<? extends UserReport> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new com.example.demo.domain.course.entity.QCourse(forProperty("course"), inits.get("course")) : null;
        this.post = inits.isInitialized("post") ? new com.example.demo.domain.board.entity.QPost(forProperty("post"), inits.get("post")) : null;
        this.reporter = inits.isInitialized("reporter") ? new QUser(forProperty("reporter")) : null;
        this.target = inits.isInitialized("target") ? new QUser(forProperty("target")) : null;
    }

}

