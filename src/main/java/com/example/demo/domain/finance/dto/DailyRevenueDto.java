package com.example.demo.domain.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class DailyRevenueDto {
    private String day;    // 날짜 (yyyy-MM-dd)
    private Long gross;    // 총매출 (결제금액)
    private Long refunds;  // 환불금액
    private Long net;      // 순매출 (총매출 - 환불)
}
