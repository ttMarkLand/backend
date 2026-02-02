package com.example.demo.domain.campaign.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QAdCampaigns is a Querydsl query type for AdCampaigns
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAdCampaigns extends EntityPathBase<AdCampaigns> {

    private static final long serialVersionUID = 19844931L;

    public static final QAdCampaigns adCampaigns = new QAdCampaigns("adCampaigns");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final StringPath clientName = createString("clientName");

    public final NumberPath<java.math.BigDecimal> contractAmount = createNumber("contractAmount", java.math.BigDecimal.class);

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final DatePath<java.time.LocalDate> endDate = createDate("endDate", java.time.LocalDate.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final DatePath<java.time.LocalDate> startDate = createDate("startDate", java.time.LocalDate.class);

    public final StringPath status = createString("status");

    public final StringPath title = createString("title");

    public final StringPath type = createString("type");

    public QAdCampaigns(String variable) {
        super(AdCampaigns.class, forVariable(variable));
    }

    public QAdCampaigns(Path<? extends AdCampaigns> path) {
        super(path.getType(), path.getMetadata());
    }

    public QAdCampaigns(PathMetadata metadata) {
        super(AdCampaigns.class, metadata);
    }

}

