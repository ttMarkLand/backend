package com.example.demo.domain.order.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.base.enums.Status;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.coupon.repository.CouponCartQueryRepository;
import com.example.demo.domain.entitlement.entity.UserEntitlement;
import com.example.demo.domain.entitlement.entity.UserEntitlementAccess;
import com.example.demo.domain.entitlement.repository.UserEntitlementAccessRepository;
import com.example.demo.domain.entitlement.repository.UserEntitlementRepository;
import com.example.demo.domain.order.dto.*;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.entity.OrderItem;
import com.example.demo.domain.order.repository.CourseCartItemRepository;
import com.example.demo.domain.order.repository.OrderItemRepository;
import com.example.demo.domain.order.repository.OrderRepository;
import com.example.demo.domain.order.toss.TossPaymentsClient;
import com.example.demo.domain.payment.entity.Payment;
import com.example.demo.domain.payment.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderPaymentService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    private final UserEntitlementRepository userEntitlementRepository;
    private final UserEntitlementAccessRepository userEntitlementAccessRepository;

    private final CouponCartQueryRepository couponCartQueryRepository;
    private final PaymentRepository paymentRepository;

    private final TossPaymentsClient tossPaymentsClient;
    private final CourseCartItemRepository courseCartItemRepository;

    @Transactional
    public OrderConfirmRes confirm(Long userId, OrderConfirmReq req) {
        if (req == null || isBlank(req.paymentKey()) || isBlank(req.orderId()) || req.amount() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "paymentKey/orderId/amount required");
        }

        Order order = orderRepository.findByOrderCodeForUpdate(req.orderId())
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "order not found"));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "not your order");
        }

        if (order.getStatus() == OrderStatus.PAID) {
            return new OrderConfirmRes(order.getOrderCode(), req.paymentKey(), "ALREADY_PAID", order.getPaidAmount());
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "order is not pending");
        }

        Long expected = order.getPaidAmount();
        if (expected == null) throw new BusinessException(ErrorCode.INTERNAL_ERROR, "paidAmount missing");
        if (!expected.equals(req.amount())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "amount mismatch");
        }

        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        if (items.isEmpty()) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "order items missing");
        }

        // ===== 사전 검증: 현재는 course(단일/장바구니)만 처리. mentoring은 추후 =====
        for (OrderItem item : items) {
            if (item.getMentoringPostId() != null) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "mentoring confirm not implemented yet");
            }
            if (item.getCourseId() == null) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "courseId missing in order item");
            }

            // 과금 전에 이미 구매 방지
            if (userEntitlementAccessRepository.findByCourseIdAndUserId(item.getCourseId(), userId).isPresent()) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "already purchased");
            }
        }

        // 쿠폰 재검증(현재 정책: 단일 COURSE일 때만)
        if (order.getCouponId() != null) {
            if (items.size() != 1) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "cart coupon not supported");
            }
            Long courseId = items.get(0).getCourseId();
            LocalDateTime now = LocalDateTime.now();
            couponCartQueryRepository.findUsableCouponCart(userId, order.getCouponId(), courseId, now)
                    .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "coupon not usable"));
        }

        TossPaymentsClient.TossConfirmRes tossRes = null;

        try {
            tossRes = tossPaymentsClient.confirm(req);

            if (tossRes == null || tossRes.totalAmount() == null || !tossRes.totalAmount().equals(req.amount())) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "toss confirm invalid response");
            }

            order.setStatus(OrderStatus.PAID);
            order.setPaidAmount(tossRes.totalAmount());
            orderRepository.save(order);

            // 쿠폰 USED 처리(단일일 때만)
            if (order.getCouponId() != null) {
                LocalDateTime now = LocalDateTime.now();
                long updated = couponCartQueryRepository.markUsedIfUnused(userId, order.getCouponId(), now);
                if (updated == 0) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "coupon already used");
                }
            }

            // Payment 적재
            String paymentKey = tossRes.paymentKey();
            if (isBlank(paymentKey)) throw new BusinessException(ErrorCode.BAD_REQUEST, "missing paymentKey");

            if (!paymentRepository.existsByProviderPaymentId(paymentKey)) {
                paymentRepository.save(
                        Payment.builder()
                                .orderId(order.getId())
                                .provider("toss")
                                .amount(tossRes.totalAmount())
                                .status(tossRes.status())
                                .providerPaymentId(paymentKey)
                                .completedAt(LocalDateTime.now())
                                .build()
                );
            }

            // 권한 부여: 아이템 N개 반복(장바구니 대응)
            LocalDateTime now = LocalDateTime.now();

            for (OrderItem item : items) {
                Long courseId = item.getCourseId();

                // 히스토리: order_item_id 기준 1회
                if (!userEntitlementRepository.existsByOrderItemId(item.getId())) {
                    userEntitlementRepository.save(
                            UserEntitlement.builder()
                                    .courseId(courseId)
                                    .orderItemId(item.getId())
                                    .userId(userId)
                                    .status(Status.APPROVED)
                                    .build()
                    );
                }

                // 활성권한 upsert
                if (userEntitlementAccessRepository.findByOrderItemId(item.getId()).isEmpty()) {
                    userEntitlementAccessRepository.findByCourseIdAndUserId(courseId, userId)
                            .ifPresentOrElse(
                                    existing -> {
                                        existing.setOrderItemId(item.getId());
                                        existing.setGrantedAt(now);
                                        userEntitlementAccessRepository.save(existing);
                                    },
                                    () -> userEntitlementAccessRepository.save(
                                            UserEntitlementAccess.builder()
                                                    .courseId(courseId)
                                                    .orderItemId(item.getId())
                                                    .userId(userId)
                                                    .grantedAt(now)
                                                    .build()
                                    )
                            );
                }
            }

            if ("CART".equals(order.getOrderType())) {
                for (OrderItem item : items) {
                    Long courseId = item.getCourseId();
                    if (courseId != null) {
                        courseCartItemRepository.deleteByUserIdAndCourseId(userId, courseId);
                    }
                }
            }

            return new OrderConfirmRes(order.getOrderCode(), tossRes.paymentKey(), tossRes.status(), tossRes.totalAmount());

        } catch (RuntimeException e) {
            if (tossRes != null && !isBlank(tossRes.paymentKey())) {
                try {
                    tossPaymentsClient.cancel(tossRes.paymentKey(), "confirm tx failed");
                } catch (Exception cancelEx) {
                    System.err.println("[order.confirm] toss cancel failed: " + cancelEx.getMessage());
                }
            }
            throw e;
        }
    }

    @Transactional
    public void fail(Long userId, OrderFailReq req) {
        if (req == null || isBlank(req.orderId())) return;

        Order order = orderRepository.findByOrderCodeForUpdate(req.orderId())
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "order not found"));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "not your order");
        }

        if (order.getStatus() == OrderStatus.PAID) return;
        if (order.getStatus() == OrderStatus.FAILED) return;
        if (order.getStatus() != OrderStatus.PENDING) return;

        order.setStatus(OrderStatus.FAILED);

        String paymentKey = null;
        Long amount = order.getPaidAmount() != null ? order.getPaidAmount()
                : (order.getTotalAmount() != null ? order.getTotalAmount() : 0L);

        if (!isBlank(paymentKey)) {
            if (!paymentRepository.existsByProviderPaymentId(paymentKey)) {
                paymentRepository.save(
                        Payment.builder()
                                .orderId(order.getId())
                                .provider("toss")
                                .amount(amount)
                                .status("FAILED")
                                .providerPaymentId(paymentKey)
                                .failedAt(LocalDateTime.now())
                                .build()
                );
            }
        } else {
            paymentRepository.save(
                    Payment.builder()
                            .orderId(order.getId())
                            .provider("toss")
                            .amount(amount)
                            .status("FAILED")
                            .failedAt(LocalDateTime.now())
                            .build()
            );
        }

        orderRepository.save(order);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
