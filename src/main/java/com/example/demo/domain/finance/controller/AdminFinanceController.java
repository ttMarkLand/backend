package com.example.demo.domain.finance.controller;

import com.example.demo.domain.finance.dto.RevenueDashboardRes;
import com.example.demo.domain.finance.dto.SalesStatResponse;
import com.example.demo.domain.finance.dto.SalesTrendResponse;
import com.example.demo.domain.finance.service.AdminFinanceService;
import com.example.demo.domain.order.dto.OrderListRes;
import com.example.demo.domain.order.dto.SearchFilterReq;
import com.example.demo.domain.finance.service.AdminOrderService;
import com.example.demo.domain.payment.service.SalesStatisticsService;
import com.example.demo.domain.settlement.dto.SettlementListRes;
import com.example.demo.domain.settlement.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/finance")
//@RolesAllowed({"ROLE_ADMIN_MASTER","ROLE_ADMIN_FINANCE"})
@RequiredArgsConstructor
public class AdminFinanceController {

    private final AdminOrderService adminOrderService;
    private final AdminFinanceService adminFinanceService;
    private final SettlementService settlementService;

    private final SalesStatisticsService statisticsService;

    // 1. 주문 목록 조회
    @GetMapping("/orderList")
    public ResponseEntity<Page<OrderListRes>> orderList(
            @ModelAttribute SearchFilterReq req,
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<OrderListRes> res = adminOrderService.getOrderList(req, pageable);
        return ResponseEntity.ok(res);
    }

    // 2. 정산 목록 조회
    @GetMapping("/settlements")
    public ResponseEntity<List<SettlementListRes>> getSettlementList(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month
    ) {
        return ResponseEntity.ok(settlementService.findAll(year, month));
    }

    // 3. [추가됨] 정산 데이터 생성 (POST 메서드가 누락되어 있어 추가했습니다)
    @PostMapping("/settlements/create")
    public ResponseEntity<String> createSettlements(
            @RequestParam int year,
            @RequestParam int month
    ) {
        settlementService.createMonthlySettlements(year, month);
        return ResponseEntity.ok("정산 생성이 완료되었습니다.");
    }

    // 4. 정산 상태 변경 (승인/지급)
    @PutMapping("/settlements/{id}/{action}")
    public ResponseEntity<String> updateSettlementStatus(
            @PathVariable Long id,
            @PathVariable String action
    ) {
        if ("approve".equalsIgnoreCase(action)) {
            settlementService.approveSettlement(id);
            return ResponseEntity.ok("승인 처리되었습니다.");
        } else if ("pay".equalsIgnoreCase(action)) {
            settlementService.completePayout(id);
            return ResponseEntity.ok("지급 완료 처리 및 대장 기록이 완료되었습니다.");
        } else {
            return ResponseEntity.badRequest().body("잘못된 명령입니다.");
        }
    }


    @GetMapping("/sales/courses")
    public ResponseEntity<List<SalesStatResponse>> getCourseSalesStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(statisticsService.getCourseSalesStatistics(from, to));
    }

    @GetMapping("/sales/trend")
    public ResponseEntity<List<SalesTrendResponse>> getSalesTrend(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(statisticsService.getMonthlySalesTrend(from, to));
    }

    @GetMapping("/revenue/dashboard")
    public ResponseEntity<RevenueDashboardRes> getRevenueDashboard() {
        return ResponseEntity.ok(adminFinanceService.getRevenueStatistics());
    }
}