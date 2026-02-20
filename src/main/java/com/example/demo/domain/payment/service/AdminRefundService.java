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
import com.example.demo.domain.payment.dto.RefundAdminRes;
import com.example.demo.domain.payment.entity.Payment;
import com.example.demo.domain.payment.entity.Refund;
import com.example.demo.domain.payment.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminRefundService {

    private final RefundRepository refundRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserEntitlementAccessRepository userEntitlementAccessRepository;
    private final TossPaymentsClient tossPaymentsClient;


    @Transactional
    public void approveRefund(Long refundId, Long adminId) {
        // 1. 환불 요청건 조회
        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "환불 요청을 찾을 수 없습니다."));

        if (refund.getStatus() != Status.PENDING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "대기 중인 환불 요청만 승인할 수 있습니다.");
        }

        Order order = refund.getOrder();
        Payment payment = refund.getPayment();

        // 2. 외부 PG사(Toss) 실제 취소 API 호출
        try {
            tossPaymentsClient.cancel(
                    payment.getProviderPaymentId(),
                    refund.getReasonDetail() != null ? refund.getReasonDetail() : refund.getReasonCode().getDescription(),
                    refund.getAmount()
            );
        } catch (Exception e) {
            log.error("Toss Refund API Failed for Refund ID: {}", refundId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "PG사 환불 요청에 실패했습니다: " + e.getMessage());
        }

        // 3. 토스 환불 성공 시 -> DB 상태들 업데이트
        refund.setStatus(Status.APPROVED);
        refund.setCompletedAt(LocalDateTime.now());
        refundRepository.save(refund);

        order.setStatus(OrderStatus.REFUND);
        order.setRefundedAmount(refund.getAmount());
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        // 4. 수강 권한 즉시 회수
        revokeEntitlements(order.getId());

    }

    @Transactional
    public void rejectRefund(Long refundId, String rejectReason, Long adminId) {
        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "환불 요청을 찾을 수 없습니다."));

        if (refund.getStatus() != Status.PENDING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "대기 중인 환불 요청만 반려할 수 있습니다.");
        }

        Order order = refund.getOrder();
        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);
        // PG사 호출 없이 상태만 취소/실패로 변경
        refund.setStatus(Status.REJECTED); // 거절 상태로 변경 (CANCELED나 REJECTED가 있다면 그것을 사용)
        refund.setFailDetail(rejectReason); // 관리자가 작성한 반려 사유
        refund.setFailedAt(LocalDateTime.now());

        refundRepository.save(refund);

        // (선택) 반려 시 유저에게 알림톡/이메일 발송 이벤트 발행
    }

    private void revokeEntitlements(Long orderId) {
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        for (OrderItem item : items) {
            userEntitlementAccessRepository.deleteByOrderItemId(item.getId());
        }
    }

    public Page<RefundAdminRes> ToDto(Page<Refund> refunds) {
        // 1. 현재 페이지의 모든 orderId 추출
        List<Long> orderIds = refunds.getContent().stream()
                .map(Refund::getOrderId)
                .distinct()
                .toList();

        // 2. 해당 주문들에 속한 모든 OrderItem을 한 번에 조회 (N+1 방지)
        // Repository에 List<OrderItem> findByOrderIdIn(List<Long> orderIds) 필요
        List<OrderItem> allItems = orderItemRepository.findByOrderIdIn(orderIds);

        // 3. orderId별로 OrderItem 리스트 그룹화
        Map<Long, List<OrderItem>> itemsByOrderId = allItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        // 4. DTO 변환 및 타이틀 매핑
        return refunds.map(r -> {
            List<OrderItem> items = itemsByOrderId.getOrDefault(r.getOrderId(), Collections.emptyList());
            String title = generateOrderTitle(items);

            // 기존에 만드신 DTO의 static 메서드 사용
            return RefundAdminRes.fromEntity(r, title);
        });
    }

    private String generateOrderTitle(List<OrderItem> items) {
        if (items.isEmpty()) return "상품 정보 없음";

        OrderItem firstItem = items.get(0);
        String name = "기타 상품";

        // Course나 MentoringPost 정보 추출
        if (firstItem.getCourse() != null) {
            name = firstItem.getCourse().getCourseName();
        } else if (firstItem.getMentoringPost() != null) {
            name = firstItem.getMentoringPost().getTitle();
        }

        if (items.size() > 1) {
            return name + " 외 " + (items.size() - 1) + "건";
        }
        return name;
    }
}