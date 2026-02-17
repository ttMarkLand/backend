package com.example.demo.domain.order.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.order.dto.*;
import com.example.demo.domain.order.service.*;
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

    private final OrderPrepareCourseService orderPrepareCourseService;
    private final OrderPrepareCourseCartService orderPrepareCourseCartService;
    private final OrderPaymentService orderPaymentService;
    private final OrderCourseCartService orderCourseCartService;

    // getOrderList만 남긴 OrderService
    private final OrderService orderService;

    // 강의 단일 prepare (기존 경로 유지)
    @PostMapping("/prepare")
    public ResponseEntity<OrderPrepareRes> prepare(
            @RequestBody OrderPrepareReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long userId = requireUserId(user);
        OrderPrepareRes res = orderPrepareCourseService.prepare(userId, req);
        return ResponseEntity.ok(res);
    }

    // 장바구니(강의 다수) prepare
    @PostMapping("/cart/prepare")
    public ResponseEntity<OrderPrepareRes> prepareCart(
            @RequestBody CartOrderPrepareReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long userId = requireUserId(user);
        OrderPrepareRes res = orderPrepareCourseCartService.prepare(userId, req);
        return ResponseEntity.ok(res);
    }

    // 공통 confirm
    @PostMapping("/confirm")
    public ResponseEntity<OrderConfirmRes> confirm(
            @RequestBody OrderConfirmReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long userId = requireUserId(user);
        OrderConfirmRes res = orderPaymentService.confirm(userId, req);
        return ResponseEntity.ok(res);
    }

    // orderList (조회)
    @GetMapping("/orderList")
    public ResponseEntity<Page<OrderListRes>> orderList(
            @ModelAttribute SearchFilterReq req,
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<OrderListRes> res = orderService.getOrderList(req, pageable);
        return ResponseEntity.ok(res);
    }



    // 공통 fail
    @PostMapping("/fail")
    public ResponseEntity<Void> fail(
            @RequestBody OrderFailReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long userId = requireUserId(user);
        orderPaymentService.fail(userId, req);
        return ResponseEntity.noContent().build();
    }

    private Long requireUserId(CustomUserDetails user) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        return user.getId();
    }

    // 장바구니 담기 (중복 담기 금지 / qty=1)
    @PostMapping("/cart/items")
    public ResponseEntity<CourseCartAddRes> addCartItem(
            @RequestBody CourseCartAddReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long userId = requireUserId(user);
        CourseCartAddRes res = orderCourseCartService.addCourse(userId, req);
        return ResponseEntity.ok(res);
    }

    // 장바구니 목록
    @GetMapping("/cart/items")
    public ResponseEntity<CourseCartListRes> getCartItems(
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long userId = requireUserId(user);
        CourseCartListRes res = orderCourseCartService.getCart(userId);
        return ResponseEntity.ok(res);
    }

    // 장바구니에서 제거 (장바구니 페이지에서 필요)
    @DeleteMapping("/cart/items/{courseId}")
    public ResponseEntity<Void> removeCartItem(
            @PathVariable Long courseId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long userId = requireUserId(user);
        orderCourseCartService.removeCourse(userId, courseId);
        return ResponseEntity.noContent().build();
    }

//    // (대기) 장바구니 적용 가능한 쿠폰 목록
//    @GetMapping("/cart/coupons")
//    public ResponseEntity<CourseCartAvailableCouponsRes> availableCoupons(
//            @AuthenticationPrincipal CustomUserDetails user
//    ) {
//        Long userId = requireUserId(user);
//        CourseCartAvailableCouponsRes res = orderCourseCartService.getAvailableCoupons(userId);
//        return ResponseEntity.ok(res);
//    }
}
