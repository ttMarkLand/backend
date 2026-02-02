package com.example.demo.domain.expert.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QExpertApplication is a Querydsl query type for ExpertApplication
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QExpertApplication extends EntityPathBase<ExpertApplication> {

    private static final long serialVersionUID = -1766326929L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QExpertApplication expertApplication = new QExpertApplication("expertApplication");

    public final com.example.demo.base.entity.QBaseRequestTimeEntity _super = new com.example.demo.base.entity.QBaseRequestTimeEntity(this);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath rejectReason = createString("rejectReason");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> reviewedAt = _super.reviewedAt;

    public final com.example.demo.domain.user.entity.QUser reviewerAdmin;

    public final NumberPath<Long> reviewerAdminId = createNumber("reviewerAdminId", Long.class);

    //inherited
    public final EnumPath<com.example.demo.base.enums.Status> status = _super.status;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> submittedAt = _super.submittedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QExpertApplication(String variable) {
        this(ExpertApplication.class, forVariable(variable), INITS);
    }

    public QExpertApplication(Path<? extends ExpertApplication> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QExpertApplication(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QExpertApplication(PathMetadata metadata, PathInits inits) {
        this(ExpertApplication.class, metadata, inits);
    }

    public QExpertApplication(Class<? extends ExpertApplication> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.reviewerAdmin = inits.isInitialized("reviewerAdmin") ? new com.example.demo.domain.user.entity.QUser(forProperty("reviewerAdmin")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

