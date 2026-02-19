package com.example.demo.domain.mentoring.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QMentoringCommunityComment is a Querydsl query type for MentoringCommunityComment
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMentoringCommunityComment extends EntityPathBase<MentoringCommunityComment> {

    private static final long serialVersionUID = -1615980183L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QMentoringCommunityComment mentoringCommunityComment = new QMentoringCommunityComment("mentoringCommunityComment");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final com.example.demo.domain.user.entity.QUser author;

    public final NumberPath<Long> authorId = createNumber("authorId", Long.class);

    public final NumberPath<Long> communityPostId = createNumber("communityPostId", Long.class);

    public final StringPath content = createString("content");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final QMentoringCommunityComment parent;

    public final NumberPath<Long> parentCommentId = createNumber("parentCommentId", Long.class);

    public final QMentoringCommunityPost post;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public QMentoringCommunityComment(String variable) {
        this(MentoringCommunityComment.class, forVariable(variable), INITS);
    }

    public QMentoringCommunityComment(Path<? extends MentoringCommunityComment> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QMentoringCommunityComment(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QMentoringCommunityComment(PathMetadata metadata, PathInits inits) {
        this(MentoringCommunityComment.class, metadata, inits);
    }

    public QMentoringCommunityComment(Class<? extends MentoringCommunityComment> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.author = inits.isInitialized("author") ? new com.example.demo.domain.user.entity.QUser(forProperty("author")) : null;
        this.parent = inits.isInitialized("parent") ? new QMentoringCommunityComment(forProperty("parent"), inits.get("parent")) : null;
        this.post = inits.isInitialized("post") ? new QMentoringCommunityPost(forProperty("post"), inits.get("post")) : null;
    }

}

