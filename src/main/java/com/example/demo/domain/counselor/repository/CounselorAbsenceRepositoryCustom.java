package com.example.demo.domain.counselor.repository;

import java.time.LocalDateTime;

public interface CounselorAbsenceRepositoryCustom {

    // 기존에 신청한 휴무와 겹치는지 검증
    boolean existsByCounselorIdAndDateRange(Long counselorId, LocalDateTime startAt, LocalDateTime endAt);

    // 신청한 휴무가 시스템의 공휴일과 겹치는지 검증
    boolean isSystemClosed(LocalDateTime startAt, LocalDateTime endAt);
}
