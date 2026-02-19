package com.example.demo.domain.order.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCourseCartItem is a Querydsl query type for CourseCartItem
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCourseCartItem extends EntityPathBase<CourseCartItem> {

    private static final long serialVersionUID = -2094696119L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCourseCartItem courseCartItem = new QCourseCartItem("courseCartItem");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final com.example.demo.domain.course.entity.QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final NumberPath<Integer> qty = createNumber("qty", Integer.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QCourseCartItem(String variable) {
        this(CourseCartItem.class, forVariable(variable), INITS);
    }

    public QCourseCartItem(Path<? extends CourseCartItem> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCourseCartItem(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCourseCartItem(PathMetadata metadata, PathInits inits) {
        this(CourseCartItem.class, metadata, inits);
    }

    public QCourseCartItem(Class<? extends CourseCartItem> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new com.example.demo.domain.course.entity.QCourse(forProperty("course"), inits.get("course")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

