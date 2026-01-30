package com.example.demo.domain.board.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QBoardStatus is a Querydsl query type for BoardStatus
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QBoardStatus extends EntityPathBase<BoardStatus> {

    private static final long serialVersionUID = -1225092091L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QBoardStatus boardStatus = new QBoardStatus("boardStatus");

    public final QBoard board;

    public final NumberPath<Long> boardId = createNumber("boardId", Long.class);

    public final StringPath defaultMarker = createString("defaultMarker");

    public final BooleanPath isDefault = createBoolean("isDefault");

    public final BooleanPath isFilterable = createBoolean("isFilterable");

    public final StringPath label = createString("label");

    public final NumberPath<Integer> sortOrder = createNumber("sortOrder", Integer.class);

    public final StringPath statusCode = createString("statusCode");

    public QBoardStatus(String variable) {
        this(BoardStatus.class, forVariable(variable), INITS);
    }

    public QBoardStatus(Path<? extends BoardStatus> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QBoardStatus(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QBoardStatus(PathMetadata metadata, PathInits inits) {
        this(BoardStatus.class, metadata, inits);
    }

    public QBoardStatus(Class<? extends BoardStatus> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.board = inits.isInitialized("board") ? new QBoard(forProperty("board")) : null;
    }

}

