package com.example.demo.domain.order.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.order.dto.MyPaymentListRes;
import com.example.demo.domain.order.dto.MyPaymentQuery;
import com.example.demo.domain.order.dto.MyPaymentRowRes;
import com.example.demo.domain.order.entity.CourseOrderItem;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.repository.CourseOrderItemRepository;
import com.example.demo.domain.order.repository.OrderQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MyPageOrderService {
    private final OrderQueryRepository orderQueryRepository;
    private final CourseOrderItemRepository courseOrderItemRepository;

    private static final DateTimeFormatter KR_FMT = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");

    public MyPaymentListRes getMyPageOrders(Long userId, MyPaymentQuery query, Pageable pageable) {

        OrderStatusFilter filter = OrderStatusFilter.from(query.status());
        String q = (query.q() == null) ? "" : query.q().trim();

        // Period를 날짜 범위로 변환
        LocalDateTime[] dateRange = calculatePeriodRange(query.period());
        LocalDateTime from = dateRange[0];
        LocalDateTime to = dateRange[1];

        // Sort를 기반으로 Pageable 재생성
        Pageable sortedPageable = applySort(pageable, query.sort());

        Page<Order> orders = orderQueryRepository.findMyOrders(
                userId,
                filter.toOrderStatuses(),
                q,
                from,
                to,
                sortedPageable);

        // 주문 ID 추출
        List<Long> orderIds = orders.getContent().stream()
                .map(Order::getId)
                .toList();

        // 주문 아이템 배치 조회 (N+1 방지)
        Map<Long, List<CourseOrderItem>> itemsByOrderId = orderIds.isEmpty()
                ? Map.of()
                : courseOrderItemRepository.findByOrderIdIn(orderIds).stream()
                        .collect(Collectors.groupingBy(CourseOrderItem::getOrderId));

        List<MyPaymentRowRes> rows = orders.getContent().stream()
                .map(o -> toRow(o, itemsByOrderId.getOrDefault(o.getId(), List.of())))
                .toList();
        // 통계 계산 (현재 페이지 내 완료된 결제 금액)
        long totalPaid = orders.getContent().stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .mapToLong(Order::getPaidAmount)
                .sum();

        // 응답 객체 조립
        var summary = new MyPaymentListRes.Summary(totalPaid, 0L, 0, "낮음");
        var pageMeta = new MyPaymentListRes.PageMeta(
                orders.getNumber() + 1, // 프론트엔드용 1-base 복구
                orders.getSize(),
                orders.getTotalElements(),
                orders.getTotalPages());

        return new MyPaymentListRes(summary, pageMeta, rows);
    }

    private MyPaymentRowRes toRow(Order o, List<CourseOrderItem> items) {
        String title = makeTitle(items);
        String paidAt = o.getOrderedAt() == null ? "-" : KR_FMT.format(o.getOrderedAt());

        return new MyPaymentRowRes(
                o.getId(),
                paidAt,
                title,
                o.getOrderCode(),
                getAmount(o),
                toStatusLabel(o.getStatus()),
                0 // 진도는 나중에
        );
    }

    private String makeTitle(List<CourseOrderItem> items) {
        if (items == null || items.isEmpty())
            return "(강의 정보 없음)";
        String first = safeTitle(items.get(0));
        int extra = items.size() - 1;
        return extra <= 0 ? first : (first + " 외 " + extra + "개");
    }

    private String safeTitle(CourseOrderItem item) {
        // 프로젝트 구조에 따라 courseTitle 컬럼이 없을 수 있음
        // 예: item.getCourse().getTitle()
        if (item.getCourse() != null && item.getCourse().getCourseName() != null) {
            return item.getCourse().getCourseName();
        }
        return "(강의명)";
    }

    private long getAmount(Order o) {
        // 프로젝트에서 totalAmount/paidAmount 등 실제 필드로 교체
        return o.getPaidAmount();
    }

    private String toStatusLabel(OrderStatus s) {
        return switch (s) {
            case PAID -> "완료";
            case REFUND -> "환불";
            case PENDING -> "대기";
            case FAILED, REJECTED -> "실패";
        };
    }

    /**
     * Period 파라미터를 날짜 범위로 변환
     * 
     * @param period "TODAY", "WEEK", "MONTH", "3MONTHS", "ALL" 등
     * @return [from, to] 배열 (null이면 제한 없음)
     */
    private LocalDateTime[] calculatePeriodRange(String period) {
        if (period == null || period.isBlank() || "ALL".equalsIgnoreCase(period)) {
            return new LocalDateTime[] { null, null };
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from;
        LocalDateTime to = now;

        switch (period.toUpperCase()) {
            case "TODAY" -> {
                from = now.toLocalDate().atStartOfDay();
                to = now.toLocalDate().atTime(LocalTime.MAX);
            }
            case "WEEK" -> from = now.minusDays(7);
            case "MONTH" -> from = now.minusDays(30);
            case "3MONTHS" -> from = now.minusDays(90);
            default -> {
                return new LocalDateTime[] { null, null };
            }
        }

        return new LocalDateTime[] { from, to };
    }

    /**
     * Sort 파라미터를 기반으로 Pageable 재생성
     * 
     * @param pageable  기존 Pageable
     * @param sortParam "LATEST", "OLDEST", "PRICE_HIGH", "PRICE_LOW"
     * @return 정렬이 적용된 새로운 Pageable
     */
    private Pageable applySort(Pageable pageable, String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            // 기본값: 최신순
            return PageRequest.of(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "orderedAt"));
        }

        Sort sort = switch (sortParam.toUpperCase()) {
            case "LATEST" -> Sort.by(Sort.Direction.DESC, "orderedAt");
            case "OLDEST" -> Sort.by(Sort.Direction.ASC, "orderedAt");
            case "PRICE_HIGH" -> Sort.by(Sort.Direction.DESC, "paidAmount");
            case "PRICE_LOW" -> Sort.by(Sort.Direction.ASC, "paidAmount");
            default -> Sort.by(Sort.Direction.DESC, "orderedAt");
        };

        return PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort);
    }

    private enum OrderStatusFilter {
        ALL,
        COMPLETED,
        PENDING,
        FAILED,
        REFUND;
        static OrderStatusFilter from(String raw) {
            if (raw == null)
                return ALL;
            return switch (raw.toUpperCase()) {
                case "COMPLETED", "PAID", "완료" -> COMPLETED;
                case "REFUND","환불","부분환불" -> REFUND;
                case "PENDING", "대기" -> PENDING;
                case "FAILED", "REJECTED", "실패" -> FAILED;
                case "ALL", "전체" -> ALL;
                default -> ALL;
            };
        }

        List<OrderStatus> toOrderStatuses() {
            return switch (this) {
                case COMPLETED -> List.of(OrderStatus.PAID);
                case REFUND ->  List.of(OrderStatus.REFUND);
                case PENDING -> List.of(OrderStatus.PENDING);
                case FAILED -> List.of(OrderStatus.FAILED, OrderStatus.REJECTED);
                case ALL -> List.of(OrderStatus.PAID, OrderStatus.PENDING, OrderStatus.FAILED, OrderStatus.REJECTED);
            };
        }
    }

}
