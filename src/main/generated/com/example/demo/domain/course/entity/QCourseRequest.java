package com.example.demo.domain.course.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCourseRequest is a Querydsl query type for CourseRequest
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCourseRequest extends EntityPathBase<CourseRequest> {

    private static final long serialVersionUID = -1689952820L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCourseRequest courseRequest = new QCourseRequest("courseRequest");

    public final com.example.demo.base.entity.QBaseRequestTimeEntity _super = new com.example.demo.base.entity.QBaseRequestTimeEntity(this);

    public final QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final NumberPath<Long> price = createNumber("price", Long.class);

    public final com.example.demo.domain.user.entity.QUser processedBy;

    public final NumberPath<Long> processedBy_id = createNumber("processedBy_id", Long.class);

    public final StringPath reason = createString("reason");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> reviewedAt = _super.reviewedAt;

    //inherited
    public final EnumPath<com.example.demo.base.enums.Status> status = _super.status;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> submittedAt = _super.submittedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QCourseRequest(String variable) {
        this(CourseRequest.class, forVariable(variable), INITS);
    }

    public QCourseRequest(Path<? extends CourseRequest> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCourseRequest(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCourseRequest(PathMetadata metadata, PathInits inits) {
        this(CourseRequest.class, metadata, inits);
    }

    public QCourseRequest(Class<? extends CourseRequest> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new QCourse(forProperty("course"), inits.get("course")) : null;
        this.processedBy = inits.isInitialized("processedBy") ? new com.example.demo.domain.user.entity.QUser(forProperty("processedBy")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

