package com.example.demo.domain.course.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QUserCourseUnitProgress is a Querydsl query type for UserCourseUnitProgress
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserCourseUnitProgress extends EntityPathBase<UserCourseUnitProgress> {

    private static final long serialVersionUID = 1795679711L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QUserCourseUnitProgress userCourseUnitProgress = new QUserCourseUnitProgress("userCourseUnitProgress");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final NumberPath<Integer> chunkSizeSec = createNumber("chunkSizeSec", Integer.class);

    public final BooleanPath completed = createBoolean("completed");

    public final DateTimePath<java.time.LocalDateTime> completedAt = createDateTime("completedAt", java.time.LocalDateTime.class);

    public final QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    public final QCoursesCurriculum courseUnit;

    public final NumberPath<Long> courseUnitId = createNumber("courseUnitId", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final NumberPath<Integer> durationSec = createNumber("durationSec", Integer.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final DateTimePath<java.time.LocalDateTime> lastAccessedAt = createDateTime("lastAccessedAt", java.time.LocalDateTime.class);

    public final NumberPath<Long> lastClientEpochMs = createNumber("lastClientEpochMs", Long.class);

    public final NumberPath<Integer> lastPositionSec = createNumber("lastPositionSec", Integer.class);

    public final NumberPath<Integer> lastSeenSec = createNumber("lastSeenSec", Integer.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public final NumberPath<Integer> watchedChunkCount = createNumber("watchedChunkCount", Integer.class);

    public final ArrayPath<byte[], Byte> watchedChunks = createArray("watchedChunks", byte[].class);

    public QUserCourseUnitProgress(String variable) {
        this(UserCourseUnitProgress.class, forVariable(variable), INITS);
    }

    public QUserCourseUnitProgress(Path<? extends UserCourseUnitProgress> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QUserCourseUnitProgress(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QUserCourseUnitProgress(PathMetadata metadata, PathInits inits) {
        this(UserCourseUnitProgress.class, metadata, inits);
    }

    public QUserCourseUnitProgress(Class<? extends UserCourseUnitProgress> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new QCourse(forProperty("course"), inits.get("course")) : null;
        this.courseUnit = inits.isInitialized("courseUnit") ? new QCoursesCurriculum(forProperty("courseUnit"), inits.get("courseUnit")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

