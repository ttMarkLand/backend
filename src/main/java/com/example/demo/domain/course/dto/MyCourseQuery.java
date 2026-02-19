package com.example.demo.domain.course.dto;

/**
 * 마이페이지 "내 강의" 조회 필터 조건
 */
public record MyCourseQuery(
        String status, // ALL | COMPLETED | REFUND | PENDING
        String sort // LATEST | OLDEST | PRICE_HIGH | PRICE_LOW
) {
}
