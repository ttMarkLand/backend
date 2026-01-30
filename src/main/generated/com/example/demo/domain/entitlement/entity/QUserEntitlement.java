package com.example.demo.domain.entitlement.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserEntitlement is a Querydsl query type for UserEntitlement
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserEntitlement extends EntityPathBase<UserEntitlement> {

    private static final long serialVersionUID = 1185892680L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QUserEntitlement userEntitlement = new QUserEntitlement("userEntitlement");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final com.example.demo.domain.course.entity.QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    public final com.example.demo.domain.order.entity.QCourseOrderItem courseOrderItem;

    public final NumberPath<Long> courseOrderItemId = createNumber("courseOrderItemId", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final DateTimePath<java.time.LocalDateTime> revokedAt = createDateTime("revokedAt", java.time.LocalDateTime.class);

    public final StringPath revokeReason = createString("revokeReason");

    public final EnumPath<com.example.demo.base.enums.Status> status = createEnum("status", com.example.demo.base.enums.Status.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QUserEntitlement(String variable) {
        this(UserEntitlement.class, forVariable(variable), INITS);
    }

    public QUserEntitlement(Path<? extends UserEntitlement> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QUserEntitlement(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QUserEntitlement(PathMetadata metadata, PathInits inits) {
        this(UserEntitlement.class, metadata, inits);
    }

    public QUserEntitlement(Class<? extends UserEntitlement> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new com.example.demo.domain.course.entity.QCourse(forProperty("course"), inits.get("course")) : null;
        this.courseOrderItem = inits.isInitialized("courseOrderItem") ? new com.example.demo.domain.order.entity.QCourseOrderItem(forProperty("courseOrderItem"), inits.get("courseOrderItem")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

