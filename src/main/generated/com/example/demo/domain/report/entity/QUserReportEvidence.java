package com.example.demo.domain.report.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QUserReportEvidence is a Querydsl query type for UserReportEvidence
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserReportEvidence extends EntityPathBase<UserReportEvidence> {

    private static final long serialVersionUID = 1467458391L;

    public static final QUserReportEvidence userReportEvidence = new QUserReportEvidence("userReportEvidence");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final StringPath attachmentsJson = createString("attachmentsJson");

    public final NumberPath<Long> authorId = createNumber("authorId", Long.class);

    public final StringPath authorNickname = createString("authorNickname");

    public final StringPath contentText = createString("contentText");

    public final StringPath contentTitle = createString("contentTitle");

    public final StringPath contentUrl = createString("contentUrl");

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final NumberPath<Long> reportId = createNumber("reportId", Long.class);

    public final NumberPath<Long> targetId = createNumber("targetId", Long.class);

    public final StringPath targetType = createString("targetType");

    public QUserReportEvidence(String variable) {
        super(UserReportEvidence.class, forVariable(variable));
    }

    public QUserReportEvidence(Path<? extends UserReportEvidence> path) {
        super(path.getType(), path.getMetadata());
    }

    public QUserReportEvidence(PathMetadata metadata) {
        super(UserReportEvidence.class, metadata);
    }

}

