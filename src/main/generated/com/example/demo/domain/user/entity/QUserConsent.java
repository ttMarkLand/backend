package com.example.demo.domain.user.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserConsent is a Querydsl query type for UserConsent
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserConsent extends EntityPathBase<UserConsent> {

    private static final long serialVersionUID = 1228380663L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QUserConsent userConsent = new QUserConsent("userConsent");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final StringPath consent_type = createString("consent_type");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final DateTimePath<java.time.LocalDateTime> given_at = createDateTime("given_at", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final com.example.demo.domain.policy.entity.QPolicy policy;

    public final NumberPath<Long> policy_id = createNumber("policy_id", Long.class);

    public final DateTimePath<java.time.LocalDateTime> revoked_at = createDateTime("revoked_at", java.time.LocalDateTime.class);

    public final BooleanPath status = createBoolean("status");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final QUser user;

    public final NumberPath<Long> user_id = createNumber("user_id", Long.class);

    public QUserConsent(String variable) {
        this(UserConsent.class, forVariable(variable), INITS);
    }

    public QUserConsent(Path<? extends UserConsent> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QUserConsent(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QUserConsent(PathMetadata metadata, PathInits inits) {
        this(UserConsent.class, metadata, inits);
    }

    public QUserConsent(Class<? extends UserConsent> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.policy = inits.isInitialized("policy") ? new com.example.demo.domain.policy.entity.QPolicy(forProperty("policy")) : null;
        this.user = inits.isInitialized("user") ? new QUser(forProperty("user")) : null;
    }

}

