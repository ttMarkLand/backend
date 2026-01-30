package com.example.demo.domain.counselor.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCounselorAbsence is a Querydsl query type for CounselorAbsence
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCounselorAbsence extends EntityPathBase<CounselorAbsence> {

    private static final long serialVersionUID = 2079288522L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCounselorAbsence counselorAbsence = new QCounselorAbsence("counselorAbsence");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final NumberPath<Long> counselorId = createNumber("counselorId", Long.class);

    public final QCounselorProfile counselorProfile;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final NumberPath<Long> createdBy = createNumber("createdBy", Long.class);

    public final com.example.demo.domain.user.entity.QUser createdByUser;

    public final DateTimePath<java.time.LocalDateTime> endAt = createDateTime("endAt", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath reason = createString("reason");

    public final DateTimePath<java.time.LocalDateTime> startAt = createDateTime("startAt", java.time.LocalDateTime.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public QCounselorAbsence(String variable) {
        this(CounselorAbsence.class, forVariable(variable), INITS);
    }

    public QCounselorAbsence(Path<? extends CounselorAbsence> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCounselorAbsence(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCounselorAbsence(PathMetadata metadata, PathInits inits) {
        this(CounselorAbsence.class, metadata, inits);
    }

    public QCounselorAbsence(Class<? extends CounselorAbsence> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.counselorProfile = inits.isInitialized("counselorProfile") ? new QCounselorProfile(forProperty("counselorProfile"), inits.get("counselorProfile")) : null;
        this.createdByUser = inits.isInitialized("createdByUser") ? new com.example.demo.domain.user.entity.QUser(forProperty("createdByUser")) : null;
    }

}

