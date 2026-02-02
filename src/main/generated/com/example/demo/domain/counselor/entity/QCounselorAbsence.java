package com.example.demo.domain.counselor.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QCounselorAbsence is a Querydsl query type for CounselorAbsence
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QCounselorAbsence extends EntityPathBase<CounselorAbsence> {

    private static final long serialVersionUID = 2079288522L;

    public static final QCounselorAbsence counselorAbsence = new QCounselorAbsence("counselorAbsence");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    public final NumberPath<Long> adminId = createNumber("adminId", Long.class);

    public final NumberPath<Long> counselorId = createNumber("counselorId", Long.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final DateTimePath<java.time.LocalDateTime> endAt = createDateTime("endAt", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath reason = createString("reason");

    public final StringPath rejectReason = createString("rejectReason");

    public final DateTimePath<java.time.LocalDateTime> startAt = createDateTime("startAt", java.time.LocalDateTime.class);

    public final EnumPath<AbsenceStatus> status = createEnum("status", AbsenceStatus.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public QCounselorAbsence(String variable) {
        super(CounselorAbsence.class, forVariable(variable));
    }

    public QCounselorAbsence(Path<? extends CounselorAbsence> path) {
        super(path.getType(), path.getMetadata());
    }

    public QCounselorAbsence(PathMetadata metadata) {
        super(CounselorAbsence.class, metadata);
    }

}

