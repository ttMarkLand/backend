package com.example.demo.domain.finance.controller;

import com.example.demo.domain.finance.service.AdminFinanceService;
import com.example.demo.domain.order.dto.OrderListRes;
import com.example.demo.domain.order.dto.SearchFilterReq;
import com.example.demo.domain.finance.service.AdminOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.RolesAllowed;

@RestController
@RequestMapping("/api/finance/")
@RolesAllowed({"ROLE_ADMIN_MASTER","ROLE_ADMIN_FINANCE"})
@RequiredArgsConstructor
public class AdminFinanceController {

    private final AdminOrderService adminOrderService;
    private final AdminFinanceService adminFinanceService;


    // orderList (조회)
    @GetMapping("/orderList")
    public ResponseEntity<Page<OrderListRes>> orderList(
            @ModelAttribute SearchFilterReq req,
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<OrderListRes> res = adminOrderService.getOrderList(req, pageable);
        return ResponseEntity.ok(res);
    }

}
