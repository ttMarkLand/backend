package com.example.demo.domain.coupon.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCouponCart is a Querydsl query type for CouponCart
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCouponCart extends EntityPathBase<CouponCart> {

    private static final long serialVersionUID = 1065633497L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCouponCart couponCart = new QCouponCart("couponCart");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final QCoupon coupon;

    public final NumberPath<Long> couponId = createNumber("couponId", Long.class);

    public final DateTimePath<java.time.LocalDateTime> expiredAt = createDateTime("expiredAt", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final DateTimePath<java.time.LocalDateTime> receivedAt = createDateTime("receivedAt", java.time.LocalDateTime.class);

    public final EnumPath<com.example.demo.base.enums.CouponStatus> status = createEnum("status", com.example.demo.base.enums.CouponStatus.class);

    public final DateTimePath<java.time.LocalDateTime> usedAt = createDateTime("usedAt", java.time.LocalDateTime.class);

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QCouponCart(String variable) {
        this(CouponCart.class, forVariable(variable), INITS);
    }

    public QCouponCart(Path<? extends CouponCart> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCouponCart(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCouponCart(PathMetadata metadata, PathInits inits) {
        this(CouponCart.class, metadata, inits);
    }

    public QCouponCart(Class<? extends CouponCart> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.coupon = inits.isInitialized("coupon") ? new QCoupon(forProperty("coupon"), inits.get("coupon")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

