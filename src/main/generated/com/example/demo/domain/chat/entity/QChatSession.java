package com.example.demo.domain.chat.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QChatSession is a Querydsl query type for ChatSession
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QChatSession extends EntityPathBase<ChatSession> {

    private static final long serialVersionUID = -1410754663L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QChatSession chatSession = new QChatSession("chatSession");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final DateTimePath<java.time.LocalDateTime> assignedAt = createDateTime("assignedAt", java.time.LocalDateTime.class);

    public final StringPath closeReason = createString("closeReason");

    public final NumberPath<Long> counselorId = createNumber("counselorId", Long.class);

    public final com.example.demo.domain.counselor.entity.QCounselorProfile counselorProfile;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final DateTimePath<java.time.LocalDateTime> endedAt = createDateTime("endedAt", java.time.LocalDateTime.class);

    public final StringPath endedBy = createString("endedBy");

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath openKey = createString("openKey");

    public final DateTimePath<java.time.LocalDateTime> queuedAt = createDateTime("queuedAt", java.time.LocalDateTime.class);

    public final DateTimePath<java.time.LocalDateTime> startedAt = createDateTime("startedAt", java.time.LocalDateTime.class);

    public final StringPath status = createString("status");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final com.example.demo.domain.user.entity.QUser user;

    public final NumberPath<Long> userId = createNumber("userId", Long.class);

    public QChatSession(String variable) {
        this(ChatSession.class, forVariable(variable), INITS);
    }

    public QChatSession(Path<? extends ChatSession> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QChatSession(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QChatSession(PathMetadata metadata, PathInits inits) {
        this(ChatSession.class, metadata, inits);
    }

    public QChatSession(Class<? extends ChatSession> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.counselorProfile = inits.isInitialized("counselorProfile") ? new com.example.demo.domain.counselor.entity.QCounselorProfile(forProperty("counselorProfile"), inits.get("counselorProfile")) : null;
        this.user = inits.isInitialized("user") ? new com.example.demo.domain.user.entity.QUser(forProperty("user")) : null;
    }

}

