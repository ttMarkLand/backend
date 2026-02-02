package com.example.demo.domain.user.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserSanctions is a Querydsl query type for UserSanctions
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserSanctions extends EntityPathBase<UserSanctions> {

    private static final long serialVersionUID = 1429405657L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QUserSanctions userSanctions = new QUserSanctions("userSanctions");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final QUser admin;

    public final NumberPath<Long> admin_id = createNumber("admin_id", Long.class);

    public final DateTimePath<java.time.LocalDateTime> expired_at = createDateTime("expired_at", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath reason = createString("reason");

    public final DateTimePath<java.time.LocalDateTime> released_at = createDateTime("released_at", java.time.LocalDateTime.class);

    public final StringPath sanction_type = createString("sanction_type");

    public final DateTimePath<java.time.LocalDateTime> started_at = createDateTime("started_at", java.time.LocalDateTime.class);

    public final QUser user;

    public final NumberPath<Long> user_id = createNumber("user_id", Long.class);

    public QUserSanctions(String variable) {
        this(UserSanctions.class, forVariable(variable), INITS);
    }

    public QUserSanctions(Path<? extends UserSanctions> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QUserSanctions(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QUserSanctions(PathMetadata metadata, PathInits inits) {
        this(UserSanctions.class, metadata, inits);
    }

    public QUserSanctions(Class<? extends UserSanctions> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.admin = inits.isInitialized("admin") ? new QUser(forProperty("admin")) : null;
        this.user = inits.isInitialized("user") ? new QUser(forProperty("user")) : null;
    }

}

