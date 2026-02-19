package com.example.demo.domain.finance.repository;

import com.example.demo.domain.finance.entity.FinancialLedger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialLedgerRepository extends JpaRepository<FinancialLedger, Long> {
}
