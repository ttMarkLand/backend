package com.example.demo.domain.mentoring.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QMentoringCommunityPost is a Querydsl query type for MentoringCommunityPost
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMentoringCommunityPost extends EntityPathBase<MentoringCommunityPost> {

    private static final long serialVersionUID = 1568758230L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QMentoringCommunityPost mentoringCommunityPost = new QMentoringCommunityPost("mentoringCommunityPost");

    public final com.example.demo.base.entity.QBasePostEntity _super = new com.example.demo.base.entity.QBasePostEntity(this);

    public final com.example.demo.domain.user.entity.QUser author;

    public final NumberPath<Long> authorId = createNumber("authorId", Long.class);

    public final EnumPath<com.example.demo.base.enums.MentoringCommunityCategory> category = createEnum("category", com.example.demo.base.enums.MentoringCommunityCategory.class);

    public final NumberPath<Integer> commentCount = createNumber("commentCount", Integer.class);

    //inherited
    public final StringPath content = _super.content;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final BooleanPath isPinned = createBoolean("isPinned");

    public final NumberPath<Integer> likeCount = createNumber("likeCount", Integer.class);

    public final QMentoringPost mentoringPost;

    public final NumberPath<Long> mentoringPostId = createNumber("mentoringPostId", Long.class);

    //inherited
    public final StringPath title = _super.title;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public QMentoringCommunityPost(String variable) {
        this(MentoringCommunityPost.class, forVariable(variable), INITS);
    }

    public QMentoringCommunityPost(Path<? extends MentoringCommunityPost> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QMentoringCommunityPost(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QMentoringCommunityPost(PathMetadata metadata, PathInits inits) {
        this(MentoringCommunityPost.class, metadata, inits);
    }

    public QMentoringCommunityPost(Class<? extends MentoringCommunityPost> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.author = inits.isInitialized("author") ? new com.example.demo.domain.user.entity.QUser(forProperty("author")) : null;
        this.mentoringPost = inits.isInitialized("mentoringPost") ? new QMentoringPost(forProperty("mentoringPost"), inits.get("mentoringPost")) : null;
    }

}

