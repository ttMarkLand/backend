package com.example.demo.domain.mentoring.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QMentoringPostTag is a Querydsl query type for MentoringPostTag
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMentoringPostTag extends EntityPathBase<MentoringPostTag> {

    private static final long serialVersionUID = 797223495L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QMentoringPostTag mentoringPostTag = new QMentoringPostTag("mentoringPostTag");

    public final com.example.demo.base.entity.QBaseTagEntity _super = new com.example.demo.base.entity.QBaseTagEntity(this);

    public final QMentoringPost mentoringPost;

    //inherited
    public final NumberPath<Long> postId = _super.postId;

    public final com.example.demo.domain.tag.entity.QTag tag;

    //inherited
    public final NumberPath<Long> tagId = _super.tagId;

    public QMentoringPostTag(String variable) {
        this(MentoringPostTag.class, forVariable(variable), INITS);
    }

    public QMentoringPostTag(Path<? extends MentoringPostTag> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QMentoringPostTag(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QMentoringPostTag(PathMetadata metadata, PathInits inits) {
        this(MentoringPostTag.class, metadata, inits);
    }

    public QMentoringPostTag(Class<? extends MentoringPostTag> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.mentoringPost = inits.isInitialized("mentoringPost") ? new QMentoringPost(forProperty("mentoringPost"), inits.get("mentoringPost")) : null;
        this.tag = inits.isInitialized("tag") ? new com.example.demo.domain.tag.entity.QTag(forProperty("tag")) : null;
    }

}

