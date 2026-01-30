package com.example.demo.domain.user.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserOauthAccounts is a Querydsl query type for UserOauthAccounts
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserOauthAccounts extends EntityPathBase<UserOauthAccounts> {

    private static final long serialVersionUID = 1454172090L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QUserOauthAccounts userOauthAccounts = new QUserOauthAccounts("userOauthAccounts");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final DateTimePath<java.time.LocalDateTime> linked_at = createDateTime("linked_at", java.time.LocalDateTime.class);

    public final StringPath provider = createString("provider");

    public final StringPath provider_email = createString("provider_email");

    public final BooleanPath provider_email_verified = createBoolean("provider_email_verified");

    public final StringPath provider_user_id = createString("provider_user_id");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final QUser user;

    public final NumberPath<Long> user_id = createNumber("user_id", Long.class);

    public QUserOauthAccounts(String variable) {
        this(UserOauthAccounts.class, forVariable(variable), INITS);
    }

    public QUserOauthAccounts(Path<? extends UserOauthAccounts> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QUserOauthAccounts(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QUserOauthAccounts(PathMetadata metadata, PathInits inits) {
        this(UserOauthAccounts.class, metadata, inits);
    }

    public QUserOauthAccounts(Class<? extends UserOauthAccounts> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.user = inits.isInitialized("user") ? new QUser(forProperty("user")) : null;
    }

}

