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
public class CounselorAbsenceRepositoryRepositoryImpl implements CounselorAbsenceRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    // 1. 이전에 신청한 휴무와 중복되는지 검증
    @Override
    public boolean existsByCounselorIdAndDateRange(Long counselorId, LocalDateTime start, LocalDateTime end) {
        Integer fetchOne = queryFactory
                .select(Expressions.ONE)
                .from(counselorAbsence)
                .where(
                        counselorAbsence.counselorId.eq(counselorId),

                        // 반려된(REJECTED) 건은 중복 체크에서 제외 (PENDING이나 APPROVED만 체크)
//                        counselorAbsence.status.ne(AbsenceStatus.REJECTED),

                        counselorAbsence.startAt.lt(end)
                                .and(counselorAbsence.endAt.gt(start))
                )
                .limit(1)
                .fetchFirst();
        return fetchOne != null;
    }

    // 2. 시스템 상 공휴일과 겹치는지 검증
    @Override
    public boolean isSystemClosed(LocalDateTime start, LocalDateTime end) {
        Integer fetchOne = queryFactory
                .selectOne()
                .from(supportClosure)
                .where(
                        supportClosure.startAt.lt(end)
                                .and(supportClosure.endAt.gt(start))
                )
                .fetchFirst();
        return fetchOne != null;
    }






}
