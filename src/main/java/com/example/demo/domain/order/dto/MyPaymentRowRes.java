package com.example.demo.domain.order.dto;

public record MyPaymentRowRes(
        Long orderId,          // Order.id
        String paidAt,         // 실제로는 Order.orderedAt 포맷 문자열 (현재 서비스 구현 기준)
        String courseTitle,    // 대표 강의명 ("A 외 N개")
        String orderCode,
        long amount,           // Order.paidAmount (현재 서비스 구현 기준)
        String method,         // 결제 수단
        String statusLabel,    // "완료" | "대기" | "실패"
        int completionPct      // 현재 0 고정(진도 붙일 때 확장)
) {
}