package com.example.demo.domain.counselor.repository;

import com.example.demo.domain.counselor.entity.AbsenceStatus;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

import static com.example.demo.domain.counselor.entity.QCounselorAbsence.counselorAbsence;
import static com.example.demo.domain.counselor.entity.QSupportClosure.supportClosure;

@Repository
@RequiredArgsConstructor
public class CounselorAbsenceRepositoryImpl implements CounselorAbsenceRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    // 1. 이전에 신청한 휴무와 중복되는지 검증
    @Override
    public boolean existsByCounselorIdAndDateRange(Long counselorId, LocalDateTime start, LocalDateTime end) {
        Integer hit = queryFactory
                .selectOne()
                .from(counselorAbsence)
                .where(
                        counselorAbsence.counselorId.eq(counselorId),
                        counselorAbsence.status.in(AbsenceStatus.PENDING, AbsenceStatus.APPROVED),

                        counselorAbsence.startAt.lt(end),
                        counselorAbsence.endAt.isNull().or(counselorAbsence.endAt.gt(start))
                )
                .fetchFirst();

        return hit != null;
    }


    // 2. 시스템 상 공휴일과 겹치는지 검증
    @Override
    public boolean isSystemClosed(LocalDateTime start, LocalDateTime end) {
        Integer fetchOne = queryFactory
                .selectOne()
                .from(supportClosure)
                .where(
                        counselorAbsence.startAt.lt(end)
                                .and(
                                        counselorAbsence.endAt.isNull()
                                                .or(counselorAbsence.endAt.gt(start))
                                )
                )
                .fetchFirst();
        return fetchOne != null;
    }
}
