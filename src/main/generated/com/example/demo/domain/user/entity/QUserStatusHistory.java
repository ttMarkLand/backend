package com.example.demo.domain.user.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserStatusHistory is a Querydsl query type for UserStatusHistory
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserStatusHistory extends EntityPathBase<UserStatusHistory> {

    private static final long serialVersionUID = 1219197023L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QUserStatusHistory userStatusHistory = new QUserStatusHistory("userStatusHistory");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final QUser admin;

    public final StringPath change_reason = createString("change_reason");

    public final DateTimePath<java.time.LocalDateTime> changed_at = createDateTime("changed_at", java.time.LocalDateTime.class);

    public final NumberPath<Long> changed_by = createNumber("changed_by", Long.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath new_status = createString("new_status");

    public final StringPath prev_status = createString("prev_status");

    public final QUser user;

    public final NumberPath<Long> user_id = createNumber("user_id", Long.class);

    public QUserStatusHistory(String variable) {
        this(UserStatusHistory.class, forVariable(variable), INITS);
    }

    public QUserStatusHistory(Path<? extends UserStatusHistory> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QUserStatusHistory(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QUserStatusHistory(PathMetadata metadata, PathInits inits) {
        this(UserStatusHistory.class, metadata, inits);
    }

    public QUserStatusHistory(Class<? extends UserStatusHistory> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.admin = inits.isInitialized("admin") ? new QUser(forProperty("admin")) : null;
        this.user = inits.isInitialized("user") ? new QUser(forProperty("user")) : null;
    }

}

