//package com.example.demo.domain.order.controller;
//
//import com.example.demo.base.exception.BusinessException;
//import com.example.demo.base.exception.ErrorCode;
//import com.example.demo.domain.auth.JWT.CustomUserDetails;
//import com.example.demo.domain.order.dto.OrderConfirmReq;
//import com.example.demo.domain.order.dto.OrderConfirmRes;
//import com.example.demo.domain.order.dto.OrderPrepareReq;
//import com.example.demo.domain.order.dto.OrderPrepareRes;
//import com.example.demo.domain.order.service.OrderService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/api/order")
//public class OrderController {
//
//    private final OrderService orderService;
//
//    @PostMapping("/prepare")
//    public ResponseEntity<OrderPrepareRes> prepare(
//            @RequestBody OrderPrepareReq req,
//            @AuthenticationPrincipal CustomUserDetails user
//    ) {
//        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
//        OrderPrepareRes res = orderService.prepare(user.getId(), req);
//        return ResponseEntity.ok(res);
//    }
//
//    @PostMapping("/confirm")
//    public ResponseEntity<OrderConfirmRes> confirm(
//            @RequestBody OrderConfirmReq req,
//            @AuthenticationPrincipal CustomUserDetails user
//    ) {
//        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
//        OrderConfirmRes res = orderService.confirm(user.getId(), req);
//        return ResponseEntity.ok(res);
//    }
//}
