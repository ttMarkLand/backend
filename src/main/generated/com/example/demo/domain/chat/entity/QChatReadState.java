package com.example.demo.domain.chat.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QChatReadState is a Querydsl query type for ChatReadState
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QChatReadState extends EntityPathBase<ChatReadState> {

    private static final long serialVersionUID = -257890082L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QChatReadState chatReadState = new QChatReadState("chatReadState");

    public final com.example.demo.base.entity.QBaseTimeNoPkEntity _super = new com.example.demo.base.entity.QBaseTimeNoPkEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final DateTimePath<java.time.LocalDateTime> lastReadAt = createDateTime("lastReadAt", java.time.LocalDateTime.class);

    public final QChatMessage lastReadMessage;

    public final NumberPath<Long> lastReadMessageId = createNumber("lastReadMessageId", Long.class);

    public final com.example.demo.domain.user.entity.QUser readerUser;

    public final NumberPath<Long> readerUserId = createNumber("readerUserId", Long.class);

    public final QChatSession session;

    public final NumberPath<Long> sessionId = createNumber("sessionId", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public QChatReadState(String variable) {
        this(ChatReadState.class, forVariable(variable), INITS);
    }

    public QChatReadState(Path<? extends ChatReadState> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QChatReadState(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QChatReadState(PathMetadata metadata, PathInits inits) {
        this(ChatReadState.class, metadata, inits);
    }

    public QChatReadState(Class<? extends ChatReadState> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.lastReadMessage = inits.isInitialized("lastReadMessage") ? new QChatMessage(forProperty("lastReadMessage"), inits.get("lastReadMessage")) : null;
        this.readerUser = inits.isInitialized("readerUser") ? new com.example.demo.domain.user.entity.QUser(forProperty("readerUser")) : null;
        this.session = inits.isInitialized("session") ? new QChatSession(forProperty("session"), inits.get("session")) : null;
    }

}

