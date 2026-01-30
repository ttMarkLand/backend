package com.example.demo.domain.order.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCourseOrderItem is a Querydsl query type for CourseOrderItem
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCourseOrderItem extends EntityPathBase<CourseOrderItem> {

    private static final long serialVersionUID = -1095671989L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCourseOrderItem courseOrderItem = new QCourseOrderItem("courseOrderItem");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final com.example.demo.domain.course.entity.QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final QOrder order;

    public final NumberPath<Long> orderId = createNumber("orderId", Long.class);

    public final NumberPath<Long> orderPrice = createNumber("orderPrice", Long.class);

    public QCourseOrderItem(String variable) {
        this(CourseOrderItem.class, forVariable(variable), INITS);
    }

    public QCourseOrderItem(Path<? extends CourseOrderItem> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCourseOrderItem(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCourseOrderItem(PathMetadata metadata, PathInits inits) {
        this(CourseOrderItem.class, metadata, inits);
    }

    public QCourseOrderItem(Class<? extends CourseOrderItem> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new com.example.demo.domain.course.entity.QCourse(forProperty("course"), inits.get("course")) : null;
        this.order = inits.isInitialized("order") ? new QOrder(forProperty("order"), inits.get("order")) : null;
    }

}

