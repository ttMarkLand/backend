package com.example.demo.domain.course.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QLearningSkill is a Querydsl query type for LearningSkill
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QLearningSkill extends EntityPathBase<LearningSkill> {

    private static final long serialVersionUID = -1808948821L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QLearningSkill learningSkill = new QLearningSkill("learningSkill");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final QCourse course;

    public final NumberPath<Long> courseId = createNumber("courseId", Long.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath skill = createString("skill");

    public QLearningSkill(String variable) {
        this(LearningSkill.class, forVariable(variable), INITS);
    }

    public QLearningSkill(Path<? extends LearningSkill> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QLearningSkill(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QLearningSkill(PathMetadata metadata, PathInits inits) {
        this(LearningSkill.class, metadata, inits);
    }

    public QLearningSkill(Class<? extends LearningSkill> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.course = inits.isInitialized("course") ? new QCourse(forProperty("course"), inits.get("course")) : null;
    }

}

