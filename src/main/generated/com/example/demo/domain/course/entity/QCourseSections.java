package com.example.demo.domain.course.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QCourseSections is a Querydsl query type for CourseSections
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCourseSections extends EntityPathBase<CourseSections> {

    private static final long serialVersionUID = 492264081L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QCourseSections courseSections = new QCourseSections("courseSections");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    public final StringPath description = createString("description");

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    public final StringPath title = createString("title");

    public QCourseSections(String variable) {
        this(CourseSections.class, forVariable(variable), INITS);
    }

    public QCourseSections(Path<? extends CourseSections> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QCourseSections(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QCourseSections(PathMetadata metadata, PathInits inits) {
        this(CourseSections.class, metadata, inits);
    }

    public QCourseSections(Class<? extends CourseSections> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new QCourse(forProperty("course"), inits.get("course")) : null;
    }

}

