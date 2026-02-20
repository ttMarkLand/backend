package com.example.demo.domain.payment.dto;

import com.example.demo.domain.payment.entity.Refund;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class RefundAdminRes {
    private Long id;
    private String reasonCode;
    private String reasonDetail;
    private Long amount;
    private LocalDateTime createdAt;

    // 프론트엔드 grid 구조에 맞춘 중첩 객체
    private OrderInfo order;

    @Getter
    @Builder
    public static class OrderInfo {
        private String orderCode;
        private String courseTitle; // 여러 건일 경우 대표 강의명 1개 혹은 "강의 외 n건"
    }

    public static RefundAdminRes fromEntity(Refund refund, String title) {
        return RefundAdminRes.builder()
                .id(refund.getId())
                .reasonCode(refund.getReasonCode().name())
                .reasonDetail(refund.getReasonDetail())
                .amount(refund.getAmount())
                .createdAt(refund.getCompletedAt())
                .order(OrderInfo.builder()
                        .orderCode(refund.getOrder().getOrderCode())
                        .courseTitle(title)
                        .build())
                .build();
    }
}