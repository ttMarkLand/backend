package com.example.demo.domain.payment.service;

import com.example.demo.domain.finance.dto.SalesStatResponse;
import com.example.demo.domain.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // 읽기 전용 트랜잭션으로 성능 최적화
public class SalesStatisticsService {

    private final PaymentRepository paymentRepository;

    // 강의별 판매 실적 조회
    public List<SalesStatResponse> getCourseSalesStatistics() {
        return paymentRepository.findSalesStatisticsByCourse();
    }

    // 필요 시 일별/월별 통계 메서드 추가
}