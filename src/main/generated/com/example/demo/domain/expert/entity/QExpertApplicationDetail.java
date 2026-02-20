package com.example.demo.domain.expert.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QExpertApplicationDetail is a Querydsl query type for ExpertApplicationDetail
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QExpertApplicationDetail extends EntityPathBase<ExpertApplicationDetail> {

    private static final long serialVersionUID = 1672016544L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QExpertApplicationDetail expertApplicationDetail = new QExpertApplicationDetail("expertApplicationDetail");

    public final StringPath accountHolder = createString("accountHolder");

    public final StringPath accountNumber = createString("accountNumber");

    public final BooleanPath agreePrivacy = createBoolean("agreePrivacy");

    public final BooleanPath agreeSettlement = createBoolean("agreeSettlement");

    public final StringPath bankCode = createString("bankCode");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final StringPath email = createString("email");

    public final QExpertApplication expertApplication;

    public final NumberPath<Long> expertApplicationId = createNumber("expertApplicationId", Long.class);

    public final StringPath phoneNumber = createString("phoneNumber");

    public final StringPath teachingAreas = createString("teachingAreas");

    public final StringPath teachingLanguages = createString("teachingLanguages");

    public QExpertApplicationDetail(String variable) {
        this(ExpertApplicationDetail.class, forVariable(variable), INITS);
    }

    public QExpertApplicationDetail(Path<? extends ExpertApplicationDetail> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QExpertApplicationDetail(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QExpertApplicationDetail(PathMetadata metadata, PathInits inits) {
        this(ExpertApplicationDetail.class, metadata, inits);
    }

    public QExpertApplicationDetail(Class<? extends ExpertApplicationDetail> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.expertApplication = inits.isInitialized("expertApplication") ? new QExpertApplication(forProperty("expertApplication"), inits.get("expertApplication")) : null;
    }

}

