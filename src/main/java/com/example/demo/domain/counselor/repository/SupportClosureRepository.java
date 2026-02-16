package com.example.demo.domain.counselor.repository;

import com.example.demo.domain.counselor.entity.SupportClosure;
import com.example.demo.domain.counselor.entity.SupportClosureSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SupportClosureRepository extends JpaRepository<SupportClosure, Long> {
    // 휴무 시작일과 종료일 사이에 해당날짜가 포함되는지
    boolean existsByStartAtLessThanEqualAndEndAtGreaterThanEqual(LocalDate date, LocalDate date2);

    // 특정 시각 at이 “휴무 구간”에 포함되는 row가 있는지
    // SELECT * FROM support_closure WHERE start_at <= ? AND end_at > ? ORDER BY source ASC, start_at ASC LIMIT 1;
    @Query("""
        select sc
          from SupportClosure sc
         where sc.startAt <= :at
           and sc.endAt > :at
         order by sc.source asc, sc.startAt asc
        """)
    Optional<SupportClosure> findFirstOverlapping(@Param("at") LocalDateTime at);

    // 관리자 화면/캘린더에서 기간 내 휴무 목록을 전체 조회할 때 사용.
    // SELECT * FROM support_closure WHERE start_at >= ? AND start_at < ? ORDER BY start_at ASC;
    List<SupportClosure> findByStartAtGreaterThanEqualAndStartAtLessThanOrderByStartAtAsc(
            LocalDateTime fromInclusive,
            LocalDateTime toExclusive
    );

    // 특정 범위에서 source=AUTO만 싹 지우고 다시 생성하기 위한 삭제 쿼리
    // 반환값 int는 삭제된 행 수(affected rows)
    // DELETE FROM support_closure WHERE source = ? AND start_at >= ? AND start_at < ?;
    @Modifying
    @Query("""
        delete from SupportClosure sc
         where sc.source = :source
           and sc.startAt >= :fromInclusive
           and sc.startAt < :toExclusive
        """)
    int deleteBySourceAndStartAtRange(
            SupportClosureSource source,
            LocalDateTime fromInclusive,
            LocalDateTime toExclusive
    );

    // 범위 내 AUTO 기존 데이터 조회(업서트/ID 유지용)
    List<SupportClosure> findBySourceAndStartAtGreaterThanEqualAndStartAtLessThan(
            SupportClosureSource source,
            LocalDateTime fromInclusive,
            LocalDateTime toExclusive
    );
}
