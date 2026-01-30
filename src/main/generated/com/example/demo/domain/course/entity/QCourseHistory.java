package com.example.demo.domain.course.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCourseHistory is a Querydsl query type for CourseHistory
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCourseHistory extends EntityPathBase<CourseHistory> {

    private static final long serialVersionUID = -1858711599L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCourseHistory courseHistory = new QCourseHistory("courseHistory");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final EnumPath<com.example.demo.base.enums.Action> action = createEnum("action", com.example.demo.base.enums.Action.class);

    public final DateTimePath<java.time.LocalDateTime> changedAt = createDateTime("changedAt", java.time.LocalDateTime.class);

    public final com.example.demo.domain.user.entity.QUser changedBy;

    public final NumberPath<Long> changedById = createNumber("changedById", Long.class);

    public final QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    public final StringPath courseName = createString("courseName");

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final NumberPath<Long> price = createNumber("price", Long.class);

    public final NumberPath<Long> revisionNo = createNumber("revisionNo", Long.class);

    public QCourseHistory(String variable) {
        this(CourseHistory.class, forVariable(variable), INITS);
    }

    public QCourseHistory(Path<? extends CourseHistory> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCourseHistory(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCourseHistory(PathMetadata metadata, PathInits inits) {
        this(CourseHistory.class, metadata, inits);
    }

    public QCourseHistory(Class<? extends CourseHistory> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.changedBy = inits.isInitialized("changedBy") ? new com.example.demo.domain.user.entity.QUser(forProperty("changedBy")) : null;
        this.course = inits.isInitialized("course") ? new QCourse(forProperty("course"), inits.get("course")) : null;
    }

}

