package com.example.demo.domain.order.dto;

import java.util.List;

public record MyPaymentListRes(
        Summary summary,
        PageMeta page,
        List<MyPaymentRowRes> content
) {
    public record Summary(
            long totalPaid,
            long totalRefund,   // 현재 0 고정(환불 로직/테이블 붙이면 계산)
            int avgCompletion,  // 현재 0 고정(진도 시스템 붙이면 계산)
            String efficiency   // 현재 "낮음" 고정(나중에 규칙 정의)
    ) {
    }

    public record PageMeta(
            int page,           // 1-base (서비스에서 orders.getNumber()+1)
            int size,
            long totalElements,
            int totalPages
    ) {
    }
}
