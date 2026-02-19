package com.example.demo.domain.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RevenueDashboardRes {
    // KPI 영역
    private Long todayRevenue;      // 오늘 매출
    private Long monthRevenue;      // 이번달 매출
    private Double refundRate;      // 환불률
    private Long settlementPending; // 정산 대기 건수

    // 차트/테이블 영역
    private List<DailyRevenueDto> dailyRevenues;
}