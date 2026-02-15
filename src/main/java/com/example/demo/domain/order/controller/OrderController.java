package com.example.demo.domain.order.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.order.dto.*;
import com.example.demo.domain.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/prepare")
    public ResponseEntity<OrderPrepareRes> prepare(
            @RequestBody OrderPrepareReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        OrderPrepareRes res = orderService.prepare(user.getId(), req);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/confirm")
    public ResponseEntity<OrderConfirmRes> confirm(
            @RequestBody OrderConfirmReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        OrderConfirmRes res = orderService.confirm(user.getId(), req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/orderList")
    public ResponseEntity<Page<OrderListRes>> orderList(
            @ModelAttribute SearchFilterReq req,
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<OrderListRes> res = orderService.getOrderList(req, pageable);
        return ResponseEntity.ok().body(res);
    }



    @PostMapping("/fail")
    public ResponseEntity<Void> fail(
            @RequestBody OrderFailReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        orderService.fail(user.getId(), req);
        return ResponseEntity.noContent().build(); // 204
    }
}


