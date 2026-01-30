package com.example.demo.domain.auth.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QAuthSession is a Querydsl query type for AuthSession
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAuthSession extends EntityPathBase<AuthSession> {

    private static final long serialVersionUID = 1619822329L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QAuthSession authSession = new QAuthSession("authSession");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final DateTimePath<java.time.LocalDateTime> expiresAt = createDateTime("expiresAt", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final DateTimePath<java.time.LocalDateTime> lastUsedAt = createDateTime("lastUsedAt", java.time.LocalDateTime.class);

    public final StringPath refreshHash = createString("refreshHash");

    public final StringPath replacedByHash = createString("replacedByHash");

    public final DateTimePath<java.time.LocalDateTime> revokedAt = createDateTime("revokedAt", java.time.LocalDateTime.class);

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QAuthSession(String variable) {
        this(AuthSession.class, forVariable(variable), INITS);
    }

    public QAuthSession(Path<? extends AuthSession> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QAuthSession(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QAuthSession(PathMetadata metadata, PathInits inits) {
        this(AuthSession.class, metadata, inits);
    }

    public QAuthSession(Class<? extends AuthSession> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

