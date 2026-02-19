package com.example.demo.domain.payment.service;

import com.example.demo.domain.finance.dto.SalesStatResponse;
import com.example.demo.domain.finance.dto.SalesTrendResponse;
import com.example.demo.domain.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // 읽기 전용 트랜잭션으로 성능 최적화
public class SalesStatisticsService {

    private final PaymentRepository paymentRepository;


    // 필요 시 일별/월별 통계 메서드 추가
    public List<SalesStatResponse> getCourseSalesStatistics(LocalDate from, LocalDate to) {
        LocalDateTime fromDt = (from == null) ? null : from.atStartOfDay();
        LocalDateTime toEx = (to == null) ? null : to.plusDays(1).atStartOfDay(); // endExclusive
        return paymentRepository.findSalesStatisticsByCourse(fromDt, toEx);
    }

    public List<SalesTrendResponse> getMonthlySalesTrend(LocalDate from, LocalDate to) {
        LocalDateTime fromDt = (from == null) ? null : from.atStartOfDay();
        LocalDateTime toEx = (to == null) ? null : to.plusDays(1).atStartOfDay();
        return paymentRepository.findMonthlySalesTrend(fromDt, toEx);
    }
}