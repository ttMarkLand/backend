package com.example.demo.domain.settlement.dto;

import com.example.demo.domain.user.entity.User;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@ToString
public class SettlementAggregationDto {

    private User instructor;
    private BigDecimal totalAmount;
    private Long totalCount;

    // [수정 포인트] 파라미터를 BigDecimal -> Long으로 변경
    public SettlementAggregationDto(User instructor, Long totalAmount) {
        this.instructor = instructor;
        // Long 값을 BigDecimal로 변환하여 저장 (null 방지)
        this.totalAmount = (totalAmount != null) ? BigDecimal.valueOf(totalAmount) : BigDecimal.ZERO;
        this.totalCount = 0L;
    }

    // (선택) 만약 count까지 집계하는 쿼리를 쓴다면 이것도 순서에 맞게 수정 필요
    public SettlementAggregationDto(User instructor, Long totalCount, Long totalAmount) {
        this.instructor = instructor;
        this.totalCount = totalCount;
        this.totalAmount = (totalAmount != null) ? BigDecimal.valueOf(totalAmount) : BigDecimal.ZERO;
    }
}