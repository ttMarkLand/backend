package com.example.demo.domain.course.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCourseReview is a Querydsl query type for CourseReview
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCourseReview extends EntityPathBase<CourseReview> {

    private static final long serialVersionUID = -1301303173L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCourseReview courseReview = new QCourseReview("courseReview");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final StringPath content = createString("content");

    public final QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final NumberPath<Byte> star = createNumber("star", Byte.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QCourseReview(String variable) {
        this(CourseReview.class, forVariable(variable), INITS);
    }

    public QCourseReview(Path<? extends CourseReview> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCourseReview(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCourseReview(PathMetadata metadata, PathInits inits) {
        this(CourseReview.class, metadata, inits);
    }

    public QCourseReview(Class<? extends CourseReview> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new QCourse(forProperty("course"), inits.get("course")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

