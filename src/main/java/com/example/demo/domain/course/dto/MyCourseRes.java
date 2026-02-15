package com.example.demo.domain.course.dto;

/**
 * 마이페이지 "내 강의" 단일 강의 응답 데이터
 */
public record MyCourseRes(
        Long courseId, // 강의 ID
        String courseName, // 강의명
        String description, // 강의 설명
        Long price, // 강의 원가
        Long orderPrice, // 실제 결제 금액
        String orderedAt, // 구매 날짜 (포맷된 문자열)
        String orderStatus, // 주문 상태 라벨 ("완료", "환불" 등)
        String instructorName, // 강사명
        int completionPct // 진도율 (현재 0 고정, 추후 확장)
) {
}
