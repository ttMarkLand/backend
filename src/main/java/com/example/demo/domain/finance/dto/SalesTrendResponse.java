package com.example.demo.domain.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SalesTrendResponse {
    private Integer year;
    private Integer month;
    private Long revenue;

    public String getYearMonth() {
        return String.format("%04d-%02d", year, month);
    }
}