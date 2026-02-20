// domain/finance/service/AdminFinanceService.java
package com.example.demo.domain.finance.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.finance.dto.RevenueChartDto;
import com.example.demo.domain.finance.dto.RevenueDashboardRes;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.repository.OrderRepository;
import com.example.demo.domain.settlement.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminFinanceService {

    private final OrderRepository orderRepository;
    private final SettlementRepository settlementRepository;

    public RevenueDashboardRes getRevenueStatistics() {
        LocalDate today = LocalDate.now();

        // 1. 기간 및 기준일 설정
        LocalDateTime startOfToday = today.atStartOfDay();
        LocalDateTime startOfMonth = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime endOfToday = today.atTime(LocalTime.MAX);

        // 차트를 위해 최대 5년 전 데이터부터 조회 (최적화)
        LocalDateTime fiveYearsAgo = today.minusYears(5).atStartOfDay();

        // 2. DB에서 한 번만 조회 (findAll 대신 기간 조회)
        List<Order> orders = orderRepository.findByOrderedAtBetween(fiveYearsAgo, endOfToday);

        // 3. 상단 KPI 계산 (오늘 매출, 이번달 매출에는 환불 건의 초기 결제액도 포함)
        Long todayRevenue = orders.stream()
                .filter(o -> o.getOrderedAt().isAfter(startOfToday))
                .filter(o -> o.getStatus() == OrderStatus.PAID || o.getStatus() == OrderStatus.REFUND)
                .mapToLong(o -> o.getPaidAmount() != null ? o.getPaidAmount() : 0L)
                .sum();

        Long monthRevenue = orders.stream()
                .filter(o -> o.getOrderedAt().isAfter(startOfMonth))
                .filter(o -> o.getStatus() == OrderStatus.PAID || o.getStatus() == OrderStatus.REFUND)
                .mapToLong(o -> o.getPaidAmount() != null ? o.getPaidAmount() : 0L)
                .sum();

        long totalOrderCount = orders.size();
        long refundCount = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.REJECTED || o.getStatus() == OrderStatus.REFUND)
                .count();
        Double refundRate = totalOrderCount == 0 ? 0.0 : ((double) refundCount / totalOrderCount) * 100;

        Long settlementPending = settlementRepository.countByStatus("PENDING");

        // 4. 차트 데이터 가공 (일별: 30일, 월별: 12개월, 연도별: 5년)
        LocalDateTime thirtyDaysAgo = today.minusDays(30).atStartOfDay();
        List<RevenueChartDto> dailyRevenues = generateChartData(orders, thirtyDaysAgo, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        LocalDateTime twelveMonthsAgo = today.minusMonths(12).withDayOfMonth(1).atStartOfDay();
        List<RevenueChartDto> monthlyRevenues = generateChartData(orders, twelveMonthsAgo, DateTimeFormatter.ofPattern("yyyy-MM"));

        List<RevenueChartDto> yearlyRevenues = generateChartData(orders, fiveYearsAgo, DateTimeFormatter.ofPattern("yyyy"));

        // 5. 결과 반환
        return RevenueDashboardRes.builder()
                .todayRevenue(todayRevenue)
                .monthRevenue(monthRevenue)
                .refundRate(refundRate)
                .settlementPending(settlementPending)
                .dailyRevenues(dailyRevenues)
                .monthlyRevenues(monthlyRevenues)
                .yearlyRevenues(yearlyRevenues)
                .build();
    }

    /**
     * 차트 데이터 그룹화 및 집계 헬퍼 메서드
     */
    private List<RevenueChartDto> generateChartData(List<Order> allOrders, LocalDateTime since, DateTimeFormatter formatter) {
        Map<String, List<Order>> grouped = allOrders.stream()
                .filter(o -> o.getOrderedAt().isAfter(since))
                .collect(Collectors.groupingBy(o -> o.getOrderedAt().format(formatter)));

        return grouped.entrySet().stream()
                .map(entry -> {
                    String label = entry.getKey();
                    List<Order> periodOrders = entry.getValue();

                    // 총매출: PAID 또는 REFUND 건의 초기 결제액 합산
                    Long gross = periodOrders.stream()
                            .filter(o -> o.getStatus() == OrderStatus.PAID || o.getStatus() == OrderStatus.REFUND)
                            .mapToLong(o -> o.getPaidAmount() != null ? o.getPaidAmount() : 0L)
                            .sum();

                    // 환불액: 상태 무관하게 refundedAmount 합산
                    Long refunds = periodOrders.stream()
                            .mapToLong(o -> o.getRefundedAmount() != null ? o.getRefundedAmount() : 0L)
                            .sum();

                    return new RevenueChartDto(label, gross, refunds, gross - refunds);
                })
                .sorted((a, b) -> a.label().compareTo(b.label())) // 과거부터 최신순으로 정렬
                .toList();
    }
}