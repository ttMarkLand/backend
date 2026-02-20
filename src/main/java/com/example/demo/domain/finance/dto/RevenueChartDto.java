// domain/finance/dto/RevenueChartDto.java
package com.example.demo.domain.finance.dto;

public record RevenueChartDto(
        String label, // "2026-02-20", "2026-02", "2026" 등
        Long gross,   // 총결제액 (환불된 원금 포함)
        Long refunds, // 환불액
        Long net      // 순수익 (gross - refunds)
) {
}