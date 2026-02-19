package com.example.demo.domain.finance.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.finance.dto.DailyRevenueDto;
import com.example.demo.domain.finance.dto.RevenueDashboardRes;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.repository.OrderRepository;
import com.example.demo.domain.payment.repository.PaymentRepository;
import com.example.demo.domain.settlement.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminFinanceService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final SettlementRepository settlementRepository; // 정산 대기 확인용

    public RevenueDashboardRes getRevenueStatistics() {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();

        // 1. 기간 설정 (최근 7일 데이터 조회 예시)
        LocalDateTime startOfToday = today.atStartOfDay();
        LocalDateTime startOfMonth = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime sevenDaysAgo = today.minusDays(6).atStartOfDay();

        // 2. 데이터 조회 (실무에서는 QueryDSL로 GroupBy 최적화 권장)
        // 여기서는 예시로 findAll 후 필터링합니다.
        // 실제로는 repository.findByOrderedAtBetween(...) 등을 사용해야 합니다.
        var orders = orderRepository.findAll();

        // 3. KPI 계산
        // 3-1. 오늘 매출 (PAID 상태인 주문의 paidAmount 합계)
        Long todayRevenue = orders.stream()
                .filter(o -> o.getOrderedAt().isAfter(startOfToday))
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .mapToLong(o -> o.getPaidAmount())
                .sum();

        // 3-2. 이번달 매출
        Long monthRevenue = orders.stream()
                .filter(o -> o.getOrderedAt().isAfter(startOfMonth))
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .mapToLong(o -> o.getPaidAmount())
                .sum();

        // 3-3. 환불률 (전체 기간 또는 이번달 기준)
        long totalOrderCount = orders.size();
        long refundCount = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.REJECTED || o.getStatus() == OrderStatus.REFUND)
                .count();
        Double refundRate = totalOrderCount == 0 ? 0.0 : ((double) refundCount / totalOrderCount) * 100;

        // 3-4. 정산 대기 (Settlement 테이블의 PENDING 상태 카운트)
        Long settlementPending = settlementRepository.countByStatus("PENDING");

        // 4. 일별 매출 (Daily Revenue) - 최근 7일
        Map<String, List<Order>> ordersByDay = orders.stream()
                .filter(o -> o.getOrderedAt().isAfter(sevenDaysAgo))
                .collect(Collectors.groupingBy(o -> o.getOrderedAt().format(DateTimeFormatter.ISO_DATE)));

        List<DailyRevenueDto> dailyRevenues = ordersByDay.entrySet().stream()
                .map(entry -> {
                    String day = entry.getKey();
                    List<Order> dayOrders = entry.getValue();

                    Long gross = dayOrders.stream()
                            .filter(o -> o.getStatus() == OrderStatus.PAID)
                            .mapToLong(o -> o.getPaidAmount())
                            .sum();

                    Long refunds = dayOrders.stream()
                            .filter(o -> o.getStatus() == OrderStatus.REFUND) // 환불된 주문
                            .mapToLong(o -> o.getPaidAmount()) // 환불 금액
                            .sum();

                    return new DailyRevenueDto(day, gross, refunds, gross - refunds);
                })
                .sorted((a, b) -> b.getDay().compareTo(a.getDay())) // 최신순 정렬
                .toList();

        return RevenueDashboardRes.builder()
                .todayRevenue(todayRevenue)
                .monthRevenue(monthRevenue)
                .refundRate(refundRate)
                .settlementPending(settlementPending)
                .dailyRevenues(dailyRevenues)
                .build();
    }
}
