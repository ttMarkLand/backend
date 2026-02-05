package com.example.demo.domain.counselor.repository;

import com.example.demo.domain.counselor.entity.SupportClosure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface SupportClosureRepository extends JpaRepository<SupportClosure, Long> {
    // 휴무 시작일과 종료일 사이에 해당날짜가 포함되는지
    boolean existsByStartAtLessThanEqualAndEndAtGreaterThanEqual(LocalDate date, LocalDate date2);
}
