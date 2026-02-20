package com.example.demo.domain.payment.dto;

import com.example.demo.base.enums.ReasonCode;
import com.example.demo.base.enums.RefundPurpose;

public record OrderRefundReq(
        String orderCode,
        RefundPurpose reasonCode, // 예: CUSTOMER_MIND_CHANGE, DEFECTIVE_SERVICE 등
        String reasonDetail    // 상세 사유 (프론트엔드 입력)
) {
}
