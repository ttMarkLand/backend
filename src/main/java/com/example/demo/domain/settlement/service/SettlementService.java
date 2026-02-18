package com.example.demo.domain.settlement.service;

import com.example.demo.domain.finance.entity.FinancialLedger;
import com.example.demo.domain.finance.repository.FinancialLedgerRepository;
import com.example.demo.domain.order.repository.OrderItemRepository;
import com.example.demo.domain.settlement.dto.SettlementAggregationDto;
import com.example.demo.domain.settlement.dto.SettlementListRes;
import com.example.demo.domain.settlement.entity.Settlement;
import com.example.demo.domain.settlement.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final OrderItemRepository orderItemRepository;
    private final FinancialLedgerRepository financialLedgerRepository;

    // 상수: 수수료율(20%), 세율(3.3%) - 실제로는 DB나 설정파일에서 관리 권장
    private static final BigDecimal PLATFORM_FEE_RATE = BigDecimal.valueOf(20.0);
    private static final BigDecimal TAX_RATE = BigDecimal.valueOf(3.3);


    @Transactional(readOnly = true)
    public List<SettlementListRes> findAll(Integer year, Integer month) {
        List<Settlement> settlements;

        if (year != null && month != null) {
            // 해당 월의 1일 ~ 말일 범위 계산
            LocalDate startDate = LocalDate.of(year, month, 1);
            LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

            // 기간 조회 (정산 기준일 periodStart가 해당 월 안에 있는 건들)
            settlements = settlementRepository.findAllByPeriodStartBetweenOrderByIdDesc(startDate, endDate);
        } else {
            // 조건 없으면 전체 조회 (최신순)
            settlements = settlementRepository.findAllByOrderByIdDesc();
        }

        // Entity -> DTO 변환
        return settlements.stream()
                .map(SettlementListRes::new)
                .collect(Collectors.toList());
    }





    /**
     * 1. 정산 데이터 생성 (배치 또는 관리자 수동 실행)
     * 특정 년/월의 매출을 집계하여 정산 레코드를 생성합니다.
     */
    public void createMonthlySettlements(int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        // 시간 범위 설정 (해당 월의 시작 00:00:00 ~ 끝 23:59:59)
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        // 1. 집계 쿼리 실행
        List<SettlementAggregationDto> aggregations = orderItemRepository.aggregateSalesByInstructor(startDateTime, endDateTime);

        for (SettlementAggregationDto agg : aggregations) {
            // 중복 생성 방지
            if (settlementRepository.existsByInstructorIdAndPeriodStart(agg.getInstructor().getId(), startDate)) {
                log.warn("이미 정산이 존재합니다: InstructorId={}, Period={}", agg.getInstructor().getId(), startDate);
                continue;
            }

            // 2. 금액 계산
            BigDecimal totalSales = agg.getTotalAmount(); // 총 판매액
            BigDecimal feeAmount = totalSales.multiply(PLATFORM_FEE_RATE).divide(BigDecimal.valueOf(100)); // 수수료
            BigDecimal taxAmount = totalSales.subtract(feeAmount).multiply(TAX_RATE).divide(BigDecimal.valueOf(100)); // 원천징수세 (매출-수수료 기준일 경우)
            // *정책에 따라 세금 계산 방식은 달라질 수 있습니다 (여기선 (매출-수수료) * 3.3% 로 가정)*

            BigDecimal payoutAmount = totalSales.subtract(feeAmount).subtract(taxAmount);

            // 3. 엔티티 생성 및 저장
            Settlement settlement = new Settlement();
            settlement.setInstructor(agg.getInstructor()); // 연관관계 설정
            settlement.setInstructorId(agg.getInstructor().getId());
            settlement.setPeriodStart(startDate);
            settlement.setPeriodEnd(endDate);
            settlement.setTotalSalesAmount(totalSales);
            settlement.setPlatformFeeRate(PLATFORM_FEE_RATE);
            settlement.setPlatformFeeAmount(feeAmount);
            settlement.setTaxAmount(taxAmount);
            settlement.setFinalPayoutAmount(payoutAmount);
            settlement.setStatus("PENDING");

            settlementRepository.save(settlement);
        }
    }

    /**
     * 2. 정산 승인 (PENDING -> APPROVED)
     */
    public void approveSettlement(Long settlementId) {
        Settlement settlement = settlementRepository.findById(settlementId)
                .orElseThrow(() -> new IllegalArgumentException("정산 내역이 없습니다."));

        if (!"PENDING".equals(settlement.getStatus())) {
            throw new IllegalStateException("대기(PENDING) 상태만 승인 가능합니다.");
        }

        settlement.setStatus("APPROVED");
        // 변경 감지로 자동 update
    }

    /**
     * 3. 지급 완료 처리 (APPROVED -> PAID)
     * - 정산 상태 변경
     * - 회계 대장(FinancialLedger)에 지출 기록 자동 생성
     */
    public void completePayout(Long settlementId) {
        Settlement settlement = settlementRepository.findById(settlementId)
                .orElseThrow(() -> new IllegalArgumentException("정산 내역이 없습니다."));

        if (!"APPROVED".equals(settlement.getStatus())) {
            throw new IllegalStateException("승인(APPROVED) 상태만 지급 처리 가능합니다.");
        }

        // 3-1. 정산 상태 업데이트
        settlement.setStatus("PAID");
        settlement.setPaidAt(LocalDateTime.now());

        // 3-2. 자금 대장(Ledger)에 기록
        FinancialLedger ledger = new FinancialLedger();
        ledger.setSettlement(settlement);
        ledger.setTransactionType("WITHDRAWAL"); // 출금
        ledger.setAmount(settlement.getFinalPayoutAmount());
        ledger.setNote(String.format("%s년 %s월 강사료 지급 (%s)",
                settlement.getPeriodStart().getYear(),
                settlement.getPeriodStart().getMonthValue(),
                settlement.getInstructor().getNickname()));

        financialLedgerRepository.save(ledger);
    }
}