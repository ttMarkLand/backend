package com.example.demo.domain.finance.repository;

import com.example.demo.domain.finance.dto.RevenueChartDto;
import com.example.demo.domain.finance.entity.FinancialLedger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FinancialLedgerRepository extends JpaRepository<FinancialLedger, Long> {

}
