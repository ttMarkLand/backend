package com.example.demo.domain.auth.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserRoles is a Querydsl query type for UserRoles
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserRoles extends EntityPathBase<UserRoles> {

    private static final long serialVersionUID = 1489739677L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QUserRoles userRoles = new QUserRoles("userRoles");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final DateTimePath<java.time.LocalDateTime> granted_at = createDateTime("granted_at", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final QRoles role;

    public final NumberPath<Long> role_id = createNumber("role_id", Long.class);

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> user_id = createNumber("user_id", Long.class);

    public QUserRoles(String variable) {
        this(UserRoles.class, forVariable(variable), INITS);
    }

    public QUserRoles(Path<? extends UserRoles> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QUserRoles(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QUserRoles(PathMetadata metadata, PathInits inits) {
        this(UserRoles.class, metadata, inits);
    }

    public QUserRoles(Class<? extends UserRoles> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.role = inits.isInitialized("role") ? new QRoles(forProperty("role")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

