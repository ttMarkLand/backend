package com.example.demo.domain.course.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCourseWishlist is a Querydsl query type for CourseWishlist
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCourseWishlist extends EntityPathBase<CourseWishlist> {

    private static final long serialVersionUID = -1424313816L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCourseWishlist courseWishlist = new QCourseWishlist("courseWishlist");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final NumberPath<Long> id = createNumber("id", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QCourseWishlist(String variable) {
        this(CourseWishlist.class, forVariable(variable), INITS);
    }

    public QCourseWishlist(Path<? extends CourseWishlist> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCourseWishlist(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCourseWishlist(PathMetadata metadata, PathInits inits) {
        this(CourseWishlist.class, metadata, inits);
    }

    public QCourseWishlist(Class<? extends CourseWishlist> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new QCourse(forProperty("course"), inits.get("course")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

