package com.example.demo.domain.counselor.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCounselorProfile is a Querydsl query type for CounselorProfile
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCounselorProfile extends EntityPathBase<CounselorProfile> {

    private static final long serialVersionUID = -1333627850L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCounselorProfile counselorProfile = new QCounselorProfile("counselorProfile");

    public final com.example.demo.domain.user.entity.QUser counselor;

    public final NumberPath<Long> counselorId = createNumber("counselorId", Long.class);

    public final DateTimePath<java.time.LocalDateTime> createdAt = createDateTime("createdAt", java.time.LocalDateTime.class);

    public final BooleanPath isActive = createBoolean("isActive");

    public final NumberPath<Integer> maxConcurrentChats = createNumber("maxConcurrentChats", Integer.class);

    public final DateTimePath<java.time.LocalDateTime> updatedAt = createDateTime("updatedAt", java.time.LocalDateTime.class);

    public QCounselorProfile(String variable) {
        this(CounselorProfile.class, forVariable(variable), INITS);
    }

    public QCounselorProfile(Path<? extends CounselorProfile> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCounselorProfile(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCounselorProfile(PathMetadata metadata, PathInits inits) {
        this(CounselorProfile.class, metadata, inits);
    }

    public QCounselorProfile(Class<? extends CounselorProfile> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.counselor = inits.isInitialized("counselor") ? new com.example.demo.domain.user.entity.QUser(forProperty("counselor")) : null;
    }

}

