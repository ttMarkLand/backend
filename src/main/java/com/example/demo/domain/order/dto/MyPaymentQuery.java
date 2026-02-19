package com.example.demo.domain.order.dto;

public record MyPaymentQuery(
        String status, // ALL | COMPLETED | PENDING | FAILED  (UI용)
        String q,       // 검색(주문번호/강의명)
        String period ,
        String sort
) {
}