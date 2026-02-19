package com.example.demo.domain.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SalesStatResponse {
    private String courseName;  // 강의명
    private Long totalSales;    // 총 매출액 (KRW 기준 Long)
    private Long sellCount;     // 판매 횟수
}