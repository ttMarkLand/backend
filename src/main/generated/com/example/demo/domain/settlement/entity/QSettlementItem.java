package com.example.demo.domain.settlement.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QSettlementItem is a Querydsl query type for SettlementItem
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QSettlementItem extends EntityPathBase<SettlementItem> {

    private static final long serialVersionUID = 1567158674L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QSettlementItem settlementItem = new QSettlementItem("settlementItem");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final NumberPath<java.math.BigDecimal> courseAmount = createNumber("courseAmount", java.math.BigDecimal.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final com.example.demo.domain.payment.entity.QPayment payment;

    public final NumberPath<Long> paymentId = createNumber("paymentId", Long.class);

    public final QSettlement settlement;

    public final NumberPath<Long> settlementId = createNumber("settlementId", Long.class);

    public QSettlementItem(String variable) {
        this(SettlementItem.class, forVariable(variable), INITS);
    }

    public QSettlementItem(Path<? extends SettlementItem> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QSettlementItem(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QSettlementItem(PathMetadata metadata, PathInits inits) {
        this(SettlementItem.class, metadata, inits);
    }

    public QSettlementItem(Class<? extends SettlementItem> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.payment = inits.isInitialized("payment") ? new com.example.demo.domain.payment.entity.QPayment(forProperty("payment"), inits.get("payment")) : null;
        this.settlement = inits.isInitialized("settlement") ? new QSettlement(forProperty("settlement"), inits.get("settlement")) : null;
    }

}

