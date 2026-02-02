package com.example.demo.domain.course.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCoursesCurriculum is a Querydsl query type for CoursesCurriculum
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCoursesCurriculum extends EntityPathBase<CoursesCurriculum> {

    private static final long serialVersionUID = 295281131L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCoursesCurriculum coursesCurriculum = new QCoursesCurriculum("coursesCurriculum");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final QCourseSections courseSection;

    public final NumberPath<Long> courseSectionId = createNumber("courseSectionId", Long.class);

    public final StringPath description = createString("description");

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    public final StringPath title = createString("title");

    public QCoursesCurriculum(String variable) {
        this(CoursesCurriculum.class, forVariable(variable), INITS);
    }

    public QCoursesCurriculum(Path<? extends CoursesCurriculum> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCoursesCurriculum(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCoursesCurriculum(PathMetadata metadata, PathInits inits) {
        this(CoursesCurriculum.class, metadata, inits);
    }

    public QCoursesCurriculum(Class<? extends CoursesCurriculum> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.courseSection = inits.isInitialized("courseSection") ? new QCourseSections(forProperty("courseSection"), inits.get("courseSection")) : null;
    }

}

