package com.example.demo.domain.mentoring.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QMenteeList is a Querydsl query type for MenteeList
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMenteeList extends EntityPathBase<MenteeList> {

    private static final long serialVersionUID = 617393642L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QMenteeList menteeList = new QMenteeList("menteeList");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    public final DatePath<java.time.LocalDate> endDate = createDate("endDate", java.time.LocalDate.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final com.example.demo.domain.user.entity.QUser mentee;

    public final NumberPath<Long> menteeId = createNumber("menteeId", Long.class);

    public final QMentoringPost mentoringPost;

    public final NumberPath<Long> mentoringPostId = createNumber("mentoringPostId", Long.class);

    public final DatePath<java.time.LocalDate> startDate = createDate("startDate", java.time.LocalDate.class);

    public QMenteeList(String variable) {
        this(MenteeList.class, forVariable(variable), INITS);
    }

    public QMenteeList(Path<? extends MenteeList> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QMenteeList(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QMenteeList(PathMetadata metadata, PathInits inits) {
        this(MenteeList.class, metadata, inits);
    }

    public QMenteeList(Class<? extends MenteeList> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.mentee = inits.isInitialized("mentee") ? new com.example.demo.domain.user.entity.QUser(forProperty("mentee")) : null;
        this.mentoringPost = inits.isInitialized("mentoringPost") ? new QMentoringPost(forProperty("mentoringPost"), inits.get("mentoringPost")) : null;
    }

}

