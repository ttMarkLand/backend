package com.example.demo.domain.settlement.dto;

import com.example.demo.domain.settlement.entity.Settlement;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class SettlementListRes {

    private Long id;
    private String instructorName;      // 강사 실명 (또는 닉네임)
    private LocalDate periodStart;      // 정산 시작일
    private LocalDate periodEnd;        // 정산 종료일
    private BigDecimal totalSalesAmount;// 총 매출액
    private BigDecimal finalPayoutAmount;// 실지급액
    private String status;              // 상태 (PENDING, APPROVED, PAID)
    private LocalDateTime createdAt;    // 생성일
    private LocalDateTime paidAt;       // 지급일 (null 가능)

    // 엔티티 -> DTO 변환 생성자
    public SettlementListRes(Settlement settlement) {
        this.id = settlement.getId();
        // User 엔티티의 name 필드 사용 (없을 경우 닉네임 사용 등 정책에 맞게 수정)
        this.instructorName = settlement.getInstructor().getNickname();
        this.periodStart = settlement.getPeriodStart();
        this.periodEnd = settlement.getPeriodEnd();
        this.totalSalesAmount = settlement.getTotalSalesAmount();
        this.finalPayoutAmount = settlement.getFinalPayoutAmount();
        this.status = settlement.getStatus();
        this.createdAt = settlement.getCreatedAt();
        this.paidAt = settlement.getPaidAt();
    }
}