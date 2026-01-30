package com.example.demo.domain.order.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QMentoringOrderItem is a Querydsl query type for MentoringOrderItem
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMentoringOrderItem extends EntityPathBase<MentoringOrderItem> {

    private static final long serialVersionUID = -691707845L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QMentoringOrderItem mentoringOrderItem = new QMentoringOrderItem("mentoringOrderItem");

    public final com.example.demo.base.entity.QBasePkEntity _super = new com.example.demo.base.entity.QBasePkEntity(this);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final com.example.demo.domain.mentoring.entity.QMentoringPost mentoringPost;

    public final NumberPath<Long> mentoringPostId = createNumber("mentoringPostId", Long.class);

    public final QOrder order;

    public final NumberPath<Long> orderId = createNumber("orderId", Long.class);

    public final NumberPath<Long> orderPrice = createNumber("orderPrice", Long.class);

    public QMentoringOrderItem(String variable) {
        this(MentoringOrderItem.class, forVariable(variable), INITS);
    }

    public QMentoringOrderItem(Path<? extends MentoringOrderItem> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QMentoringOrderItem(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QMentoringOrderItem(PathMetadata metadata, PathInits inits) {
        this(MentoringOrderItem.class, metadata, inits);
    }

    public QMentoringOrderItem(Class<? extends MentoringOrderItem> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.mentoringPost = inits.isInitialized("mentoringPost") ? new com.example.demo.domain.mentoring.entity.QMentoringPost(forProperty("mentoringPost"), inits.get("mentoringPost")) : null;
        this.order = inits.isInitialized("order") ? new QOrder(forProperty("order"), inits.get("order")) : null;
    }

}

