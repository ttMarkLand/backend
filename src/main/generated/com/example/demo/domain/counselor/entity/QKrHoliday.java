package com.example.demo.domain.counselor.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QKrHoliday is a Querydsl query type for KrHoliday
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QKrHoliday extends EntityPathBase<KrHoliday> {

    private static final long serialVersionUID = 1540431884L;

    public static final QKrHoliday krHoliday = new QKrHoliday("krHoliday");

    public final DatePath<java.time.LocalDate> holidayDate = createDate("holidayDate", java.time.LocalDate.class);

    public final StringPath name = createString("name");

    public QKrHoliday(String variable) {
        super(KrHoliday.class, forVariable(variable));
    }

    public QKrHoliday(Path<? extends KrHoliday> path) {
        super(path.getType(), path.getMetadata());
    }

    public QKrHoliday(PathMetadata metadata) {
        super(KrHoliday.class, metadata);
    }

}

