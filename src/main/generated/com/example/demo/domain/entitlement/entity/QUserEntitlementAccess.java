package com.example.demo.domain.entitlement.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserEntitlementAccess is a Querydsl query type for UserEntitlementAccess
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserEntitlementAccess extends EntityPathBase<UserEntitlementAccess> {

    private static final long serialVersionUID = 1134679244L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QUserEntitlementAccess userEntitlementAccess = new QUserEntitlementAccess("userEntitlementAccess");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final com.example.demo.domain.course.entity.QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    public final com.example.demo.domain.order.entity.QCourseOrderItem courseOrderItem;

    public final NumberPath<Long> courseOrderItemId = createNumber("courseOrderItemId", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final DateTimePath<java.time.LocalDateTime> grantedAt = createDateTime("grantedAt", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QUserEntitlementAccess(String variable) {
        this(UserEntitlementAccess.class, forVariable(variable), INITS);
    }

    public QUserEntitlementAccess(Path<? extends UserEntitlementAccess> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QUserEntitlementAccess(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QUserEntitlementAccess(PathMetadata metadata, PathInits inits) {
        this(UserEntitlementAccess.class, metadata, inits);
    }

    public QUserEntitlementAccess(Class<? extends UserEntitlementAccess> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new com.example.demo.domain.course.entity.QCourse(forProperty("course"), inits.get("course")) : null;
        this.courseOrderItem = inits.isInitialized("courseOrderItem") ? new com.example.demo.domain.order.entity.QCourseOrderItem(forProperty("courseOrderItem"), inits.get("courseOrderItem")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

