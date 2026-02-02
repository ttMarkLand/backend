package com.example.demo.domain.finance.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QFinancialLedger is a Querydsl query type for FinancialLedger
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QFinancialLedger extends EntityPathBase<FinancialLedger> {

    private static final long serialVersionUID = 938511083L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QFinancialLedger financialLedger = new QFinancialLedger("financialLedger");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final com.example.demo.domain.campaign.entity.QAdCampaigns adCampaign;

    public final NumberPath<java.math.BigDecimal> amount = createNumber("amount", java.math.BigDecimal.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath note = createString("note");

    public final com.example.demo.domain.settlement.entity.QSettlement settlement;

    public final DateTimePath<java.time.LocalDateTime> transactionDate = createDateTime("transactionDate", java.time.LocalDateTime.class);

    public final StringPath transactionType = createString("transactionType");

    public QFinancialLedger(String variable) {
        this(FinancialLedger.class, forVariable(variable), INITS);
    }

    public QFinancialLedger(Path<? extends FinancialLedger> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QFinancialLedger(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QFinancialLedger(PathMetadata metadata, PathInits inits) {
        this(FinancialLedger.class, metadata, inits);
    }

    public QFinancialLedger(Class<? extends FinancialLedger> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.adCampaign = inits.isInitialized("adCampaign") ? new com.example.demo.domain.campaign.entity.QAdCampaigns(forProperty("adCampaign")) : null;
        this.settlement = inits.isInitialized("settlement") ? new com.example.demo.domain.settlement.entity.QSettlement(forProperty("settlement"), inits.get("settlement")) : null;
    }

}

