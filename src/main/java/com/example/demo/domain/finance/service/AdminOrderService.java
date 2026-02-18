package com.example.demo.domain.finance.service;

import com.example.demo.domain.order.dto.OrderListRes;
import com.example.demo.domain.order.dto.SearchFilterReq;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.repository.OrderQueryRepository;
import com.example.demo.domain.payment.entity.Payment;
import com.example.demo.domain.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminOrderService {

    private final OrderQueryRepository orderQueryRepository;
    private final PaymentRepository paymentRepository;

    @RolesAllowed("ROLE_ADMIN")
    @Transactional(readOnly = true)
    public Page<OrderListRes> getOrderList(SearchFilterReq req, Pageable pageable) {

        // 1) Order 페이징 조회
        Page<Order> page = orderQueryRepository.searchOrders(req, pageable);
        List<Order> orders = page.getContent();

        // 빈 페이지면 바로 반환
        if (orders.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, page.getTotalElements());
        }

        // 2) orderIds 추출
        List<Long> orderIds = orders.stream().map(Order::getId).toList();

        // 3) Payment를 한 번에 조회 (N+1 방지)
        List<Payment> payments = paymentRepository.findByOrderIdIn(orderIds);

        // 4) 주문당 대표 Payment 1건 선택(최신 completedAt 우선)
        Map<Long, Payment> paymentByOrderId = new HashMap<>();
        for (Payment p : payments) {
            Long oid = p.getOrderId();
            Payment prev = paymentByOrderId.get(oid);

            if (prev == null) {
                paymentByOrderId.put(oid, p);
                continue;
            }

            LocalDateTime prevTime = prev.getCompletedAt() != null ? prev.getCompletedAt() : prev.getRequestedAt();
            LocalDateTime curTime = p.getCompletedAt() != null ? p.getCompletedAt() : p.getRequestedAt();

            boolean curIsNewer =
                    prevTime == null ? (curTime != null) :
                            (curTime != null && curTime.isAfter(prevTime));

            if (curIsNewer) {
                paymentByOrderId.put(oid, p);
            }
        }

        // 5) OrderListRes 조립
        List<OrderListRes> content = orders.stream()
                .map(o -> {
                    Payment pay = paymentByOrderId.get(o.getId());

                    return new OrderListRes(
                            o.getOrderCode(),
                            o.getUserId(),
                            o.getStatus(),
                            o.getOrderedAt(),

                            o.getTotalAmount(),
                            o.getDiscountAmount(),
                            o.getPaidAmount(),

                            o.getCouponId(),
                            o.getDiscountPercent(),

                            pay == null ? null : String.valueOf(pay.getProvider()),
                            pay == null ? null : String.valueOf(pay.getStatus()),
                            pay == null ? null : pay.getCompletedAt()
                    );
                })
                .toList();

        return new PageImpl<>(content, pageable, page.getTotalElements());
    }

}
