package com.example.demo.domain.course.dto;

import java.util.List;

/**
 * 마이페이지 "내 강의" 목록 응답 (페이징)
 */
public record MyCoursesListRes(
        Summary summary,
        PageMeta page,
        List<MyCourseRes> content) {
    public record Summary(
            long totalPaid, // 총 결제 금액
            long totalRefund, // 총 환불 금액 (현재 0 고정)
            int avgCompletion, // 평균 진도율 (현재 0 고정)
            int totalCourses // 총 강의 수
    ) {
    }

    public record PageMeta(
            int page, // 1-base 페이지 번호
            int size, // 페이지 크기
            long totalElements, // 전체 요소 수
            int totalPages // 전체 페이지 수
    ) {
    }
}
