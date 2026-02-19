package com.example.demo.domain.course.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCourseAtt is a Querydsl query type for CourseAtt
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCourseAtt extends EntityPathBase<CourseAtt> {

    private static final long serialVersionUID = 1270942814L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCourseAtt courseAtt = new QCourseAtt("courseAtt");

    public final com.example.demo.base.entity.QBaseAttEntity _super = new com.example.demo.base.entity.QBaseAttEntity(this);

    public final EnumPath<com.example.demo.base.enums.AttPurpose> attPurpose = createEnum("attPurpose", com.example.demo.base.enums.AttPurpose.class);

    //inherited
    public final StringPath checksum = _super.checksum;

    //inherited
    public final StringPath contentType = _super.contentType;

    public final QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    public final QCoursesCurriculum coursesCurriculum;

    public final NumberPath<Long> coursesCurriculumId = createNumber("coursesCurriculumId", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final NumberPath<Integer> durationSec = createNumber("durationSec", Integer.class);

    //inherited
    public final NumberPath<Long> fileSizeBytes = _super.fileSizeBytes;

    //inherited
    public final NumberPath<Long> id = _super.id;

    //inherited
    public final StringPath originalFileName = _super.originalFileName;

    //inherited
    public final StringPath s3Key = _super.s3Key;

    //inherited
    public final EnumPath<com.example.demo.base.enums.StorageProvider> storageProvider = _super.storageProvider;

    public QCourseAtt(String variable) {
        this(CourseAtt.class, forVariable(variable), INITS);
    }

    public QCourseAtt(Path<? extends CourseAtt> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCourseAtt(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCourseAtt(PathMetadata metadata, PathInits inits) {
        this(CourseAtt.class, metadata, inits);
    }

    public QCourseAtt(Class<? extends CourseAtt> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new QCourse(forProperty("course"), inits.get("course")) : null;
        this.coursesCurriculum = inits.isInitialized("coursesCurriculum") ? new QCoursesCurriculum(forProperty("coursesCurriculum"), inits.get("coursesCurriculum")) : null;
    }

}

