package com.example.demo.domain.payment.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.base.enums.Status;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.entitlement.repository.UserEntitlementAccessRepository;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.entity.OrderItem;
import com.example.demo.domain.order.repository.OrderItemRepository;
import com.example.demo.domain.order.repository.OrderRepository;
import com.example.demo.domain.order.toss.TossPaymentsClient;
import com.example.demo.domain.payment.dto.OrderRefundReq;
import com.example.demo.domain.payment.entity.Payment;
import com.example.demo.domain.payment.entity.Refund;
import com.example.demo.domain.payment.repository.PaymentRepository;
import com.example.demo.domain.payment.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderRefundService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final TossPaymentsClient tossPaymentsClient;
    private final UserEntitlementAccessRepository userEntitlementAccessRepository;

    @Transactional
    public void requestRefund(Long userId, OrderRefundReq req) {
        // 1. 주문 조회 및 소유자 검증
        Order order = orderRepository.findByOrderCodeForUpdate(req.orderCode())
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "주문을 찾을 수 없습니다."));


        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "본인의 주문만 환불할 수 있습니다.");
        }

        if (order.getStatus() != OrderStatus.PAID) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "결제 완료된 주문만 환불이 가능합니다.");
        }

        // 2. 이미 처리 중(PENDING)인 환불 요청이 있는지 중복 검증 (필수 방어 로직)
        boolean alreadyRequested = refundRepository.existsByOrderIdAndStatus(order.getId(), Status.PENDING);
        if (alreadyRequested) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "이미 환불 요청이 접수되어 관리자 확인 중입니다.");
        }

        // 3. 결제 내역(Payment) 조회
        Payment payment = paymentRepository.findFirstByOrderIdOrderByCompletedAtDesc(order.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_ERROR, "결제 정보를 찾을 수 없습니다."));

        // 4. 환불 내역(Refund) PENDING 상태로 DB에 저장 (PG사 호출 안 함!)
        Refund refund = new Refund();
        refund.setOrderId(order.getId());
        refund.setPaymentId(payment.getId());
        refund.setReasonCode(req.reasonCode());
        refund.setReasonDetail(req.reasonDetail());
        refund.setAmount(order.getPaidAmount()); // 전액 환불 요청
        refund.setStatus(Status.PENDING); //


        refundRepository.save(refund);

        order.setStatus(OrderStatus.PENDING);
        orderRepository.save(order);
    }
}