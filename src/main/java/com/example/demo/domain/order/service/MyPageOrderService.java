package com.example.demo.domain.order.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.order.dto.MyPaymentListRes;
import com.example.demo.domain.order.dto.MyPaymentQuery;
import com.example.demo.domain.order.dto.MyPaymentRowRes;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.entity.OrderItem;
import com.example.demo.domain.order.repository.OrderItemRepository;
import com.example.demo.domain.order.repository.OrderQueryRepository;
import com.example.demo.domain.payment.entity.Payment;
import com.example.demo.domain.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MyPageOrderService {

    private final OrderQueryRepository orderQueryRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;

    private static final DateTimeFormatter KR_FMT = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");

    public MyPaymentListRes getMyPageOrders(Long userId, MyPaymentQuery query, Pageable pageable) {

        OrderStatusFilter filter = OrderStatusFilter.from(query.status());
        String q = (query.q() == null) ? "" : query.q().trim();

        LocalDateTime[] dateRange = calculatePeriodRange(query.period());
        LocalDateTime from = dateRange[0];
        LocalDateTime to = dateRange[1];

        Pageable sortedPageable = applySort(pageable, query.sort());

        Page<Order> orders = orderQueryRepository.findMyOrders(
                userId,
                filter.toOrderStatuses(),
                q,
                from,
                to,
                sortedPageable
        );

        List<Long> orderIds = orders.getContent().stream()
                .map(Order::getId)
                .toList();

        // OrderItem 배치 조회 (N+1 방지)
        Map<Long, List<OrderItem>> itemsByOrderId = orderIds.isEmpty()
                ? Map.of()
                : orderItemRepository.findByOrderIdIn(orderIds).stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        // Payment 배치 조회 (orderId -> 최신 Payment 1건)
        Map<Long, Payment> paymentByOrderId = orderIds.isEmpty()
                ? Map.of()
                : paymentRepository.findByOrderIdIn(orderIds).stream()
                .collect(Collectors.toMap(
                        Payment::getOrderId,
                        p -> p,
                        this::pickLatestPayment
                ));

        List<MyPaymentRowRes> rows = orders.getContent().stream()
                .map(o -> toRow(
                        o,
                        itemsByOrderId.getOrDefault(o.getId(), List.of()),
                        paymentByOrderId.get(o.getId())
                ))
                .toList();

        // 통계 계산 (현재 페이지 내 완료된 결제 금액) - null-safe
        long totalPaid = orders.getContent().stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .mapToLong(o -> o.getPaidAmount() == null ? 0L : o.getPaidAmount())
                .sum();

        var summary = new MyPaymentListRes.Summary(totalPaid, 0L, 0, "낮음");
        var pageMeta = new MyPaymentListRes.PageMeta(
                orders.getNumber() + 1,
                orders.getSize(),
                orders.getTotalElements(),
                orders.getTotalPages()
        );

        return new MyPaymentListRes(summary, pageMeta, rows);
    }

    private Payment pickLatestPayment(Payment a, Payment b) {
        LocalDateTime at = a.getCompletedAt();
        LocalDateTime bt = b.getCompletedAt();

        // completedAt 기준 최신 1건, 둘 다 null이면 뒤(b)
        if (at == null && bt == null) return b;
        if (at == null) return b;
        if (bt == null) return a;
        return at.isAfter(bt) ? a : b;
    }

    private MyPaymentRowRes toRow(Order o, List<OrderItem> items, Payment payment) {
        String title = makeTitle(items);

        String paidAt = formatPaidAt(o, payment);
        String method = resolveMethod(payment);

        return new MyPaymentRowRes(
                o.getId(),
                paidAt,
                title,
                o.getOrderCode(),
                getAmount(o, payment),
                method,
                toStatusLabel(o.getStatus()),
                0
        );
    }

    private String makeTitle(List<OrderItem> items) {
        if (items == null || items.isEmpty()) return "(강의 정보 없음)";
        String first = safeTitle(items.get(0));
        int extra = items.size() - 1;
        return extra <= 0 ? first : (first + " 외 " + extra + "개");
    }

    private String safeTitle(OrderItem item) {
        if (item.getCourse() != null && item.getCourse().getCourseName() != null) {
            return item.getCourse().getCourseName();
        }
        if (item.getMentoringPost() != null && item.getMentoringPost().getTitle() != null) {
            return item.getMentoringPost().getTitle();
        }
        return "(상품명)";
    }

    private String formatPaidAt(Order o, Payment payment) {
        LocalDateTime dt = (payment != null) ? payment.getCompletedAt() : null;
        if (dt == null) dt = o.getOrderedAt();
        return dt == null ? "-" : KR_FMT.format(dt);
    }

    private long getAmount(Order o, Payment payment) {
        Long paid = o.getPaidAmount();
        if (paid != null && paid > 0) return paid;

        if (payment != null && payment.getAmount() != null) return payment.getAmount();

        return o.getTotalAmount() == null ? 0L : o.getTotalAmount();
    }

    private String resolveMethod(Payment payment) {
        if (payment == null) return "기타";

        // 현재 엔티티 기준: provider로만 라벨링 (정확한 method 컬럼 없으면 이게 최선)
        String provider = payment.getProvider();
        if (provider == null || provider.isBlank()) return "기타";

        return switch (provider.toLowerCase()) {
            case "toss" -> "간편결제";
            case "kcp", "inicis" -> "카드";
            default -> "기타";
        };
    }

    private String toStatusLabel(OrderStatus s) {
        return switch (s) {
            case PAID -> "완료";
            case REFUND -> "환불";
            case PENDING -> "대기";
            case FAILED, REJECTED -> "실패";
        };
    }

    private LocalDateTime[] calculatePeriodRange(String period) {
        if (period == null || period.isBlank() || "ALL".equalsIgnoreCase(period)) {
            return new LocalDateTime[]{null, null};
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from;
        LocalDateTime to = now;

        switch (period.toUpperCase()) {
            case "1M" -> from = now.minusMonths(1);
            case "3M" -> from = now.minusMonths(3);
            case "6M" -> from = now.minusMonths(6);
            default -> { return new LocalDateTime[]{null, null}; }
        }

        return new LocalDateTime[]{from, to};
    }

    private Pageable applySort(Pageable pageable, String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return PageRequest.of(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "orderedAt")
            );
        }

        Sort sort = switch (sortParam.toUpperCase()) {
            case "LATEST" -> Sort.by(Sort.Direction.DESC, "orderedAt");
            case "OLDEST" -> Sort.by(Sort.Direction.ASC, "orderedAt");
            case "PRICE_DESC" -> Sort.by(Sort.Direction.DESC, "paidAmount");
            case "PRICE_ASC" -> Sort.by(Sort.Direction.ASC, "paidAmount");
            default -> Sort.by(Sort.Direction.DESC, "orderedAt");
        };

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }

    private enum OrderStatusFilter {
        ALL, COMPLETED, PENDING, FAILED, REFUND;

        static OrderStatusFilter from(String raw) {
            if (raw == null) return ALL;
            return switch (raw.toUpperCase()) {
                case "COMPLETED", "PAID", "완료" -> COMPLETED;
                case "REFUND", "환불", "부분환불" -> REFUND;
                case "PENDING", "대기" -> PENDING;
                case "FAILED", "REJECTED", "실패" -> FAILED;
                case "ALL", "전체" -> ALL;
                default -> ALL;
            };
        }

        List<OrderStatus> toOrderStatuses() {
            return switch (this) {
                case COMPLETED -> List.of(OrderStatus.PAID);
                case REFUND -> List.of(OrderStatus.REFUND);
                case PENDING -> List.of(OrderStatus.PENDING);
                case FAILED -> List.of(OrderStatus.FAILED, OrderStatus.REJECTED);
                case ALL -> List.of(
                        OrderStatus.PAID,
                        OrderStatus.REFUND,   // ✅ ALL에 환불 포함
                        OrderStatus.PENDING,
                        OrderStatus.FAILED,
                        OrderStatus.REJECTED
                );
            };
        }
    }
}
