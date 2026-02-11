package com.example.demo.domain.chat.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QChatFlows is a Querydsl query type for ChatFlows
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QChatFlows extends EntityPathBase<ChatFlows> {

    private static final long serialVersionUID = -308240696L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QChatFlows chatFlows = new QChatFlows("chatFlows");

    public final StringPath actionCode = createString("actionCode");

    public final StringPath buttonText = createString("buttonText");

    public final ListPath<ChatFlows, QChatFlows> children = this.<ChatFlows, QChatFlows>createList("children", ChatFlows.class, QChatFlows.class, PathInits.DIRECT2);

    public final NumberPath<Integer> displayOrder = createNumber("displayOrder", Integer.class);

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final BooleanPath isActive = createBoolean("isActive");

    public final QChatFlows nextNode;

    public final EnumPath<com.example.demo.base.enums.NodeType> nodeType = createEnum("nodeType", com.example.demo.base.enums.NodeType.class);

    public final QChatFlows parentId;

    public final StringPath responseMessage = createString("responseMessage");

    public QChatFlows(String variable) {
        this(ChatFlows.class, forVariable(variable), INITS);
    }

    public QChatFlows(Path<? extends ChatFlows> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QChatFlows(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QChatFlows(PathMetadata metadata, PathInits inits) {
        this(ChatFlows.class, metadata, inits);
    }

    public QChatFlows(Class<? extends ChatFlows> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.nextNode = inits.isInitialized("nextNode") ? new QChatFlows(forProperty("nextNode"), inits.get("nextNode")) : null;
        this.parentId = inits.isInitialized("parentId") ? new QChatFlows(forProperty("parentId"), inits.get("parentId")) : null;
    }

}

