// domain/finance/dto/RevenueDashboardRes.java
package com.example.demo.domain.finance.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class RevenueDashboardRes {
    // 상단 KPI
    private Long todayRevenue;
    private Long monthRevenue;
    private Double refundRate;
    private Long settlementPending;

    // 차트용 데이터 (일별, 월별, 연도별)
    private List<RevenueChartDto> dailyRevenues;
    private List<RevenueChartDto> monthlyRevenues;
    private List<RevenueChartDto> yearlyRevenues;
}