package com.example.demo.domain.settlement.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QSettlement is a Querydsl query type for Settlement
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QSettlement extends EntityPathBase<Settlement> {

    private static final long serialVersionUID = -936637985L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QSettlement settlement = new QSettlement("settlement");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final NumberPath<java.math.BigDecimal> finalPayoutAmount = createNumber("finalPayoutAmount", java.math.BigDecimal.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final com.example.demo.domain.user.entity.QUser instructor;

    public final NumberPath<Long> instructorId = createNumber("instructorId", Long.class);

    public final DateTimePath<java.time.LocalDateTime> paidAt = createDateTime("paidAt", java.time.LocalDateTime.class);

    public final DatePath<java.time.LocalDate> periodEnd = createDate("periodEnd", java.time.LocalDate.class);

    public final DatePath<java.time.LocalDate> periodStart = createDate("periodStart", java.time.LocalDate.class);

    public final NumberPath<java.math.BigDecimal> platformFeeAmount = createNumber("platformFeeAmount", java.math.BigDecimal.class);

    public final NumberPath<java.math.BigDecimal> platformFeeRate = createNumber("platformFeeRate", java.math.BigDecimal.class);

    public final StringPath status = createString("status");

    public final NumberPath<java.math.BigDecimal> taxAmount = createNumber("taxAmount", java.math.BigDecimal.class);

    public final NumberPath<java.math.BigDecimal> totalSalesAmount = createNumber("totalSalesAmount", java.math.BigDecimal.class);

    public QSettlement(String variable) {
        this(Settlement.class, forVariable(variable), INITS);
    }

    public QSettlement(Path<? extends Settlement> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QSettlement(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QSettlement(PathMetadata metadata, PathInits inits) {
        this(Settlement.class, metadata, inits);
    }

    public QSettlement(Class<? extends Settlement> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.instructor = inits.isInitialized("instructor") ? new com.example.demo.domain.user.entity.QUser(forProperty("instructor")) : null;
    }

}

