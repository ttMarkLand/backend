package com.example.demo.domain.counselor.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QSupportClosure is a Querydsl query type for SupportClosure
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QSupportClosure extends EntityPathBase<SupportClosure> {

    private static final long serialVersionUID = -375503L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QSupportClosure supportClosure = new QSupportClosure("supportClosure");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final com.example.demo.domain.user.entity.QUser admin;

    public final NumberPath<Long> adminId = createNumber("adminId", Long.class);

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final DateTimePath<java.time.LocalDateTime> endAt = createDateTime("endAt", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath reason = createString("reason");

    public final EnumPath<SupportClosureSource> source = createEnum("source", SupportClosureSource.class);

    public final DateTimePath<java.time.LocalDateTime> startAt = createDateTime("startAt", java.time.LocalDateTime.class);

    public QSupportClosure(String variable) {
        this(SupportClosure.class, forVariable(variable), INITS);
    }

    public QSupportClosure(Path<? extends SupportClosure> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QSupportClosure(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QSupportClosure(PathMetadata metadata, PathInits inits) {
        this(SupportClosure.class, metadata, inits);
    }

    public QSupportClosure(Class<? extends SupportClosure> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.admin = inits.isInitialized("admin") ? new com.example.demo.domain.user.entity.QUser(forProperty("admin")) : null;
    }

}

