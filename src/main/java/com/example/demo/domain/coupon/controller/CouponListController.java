package com.example.demo.domain.coupon.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.coupon.dto.CouponDetailRes;
import com.example.demo.domain.coupon.dto.CouponListRes;
import com.example.demo.domain.coupon.service.CouponListService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/coupon")
public class CouponListController {

    private final CouponListService couponListService;

    @GetMapping("/myList")
    public ResponseEntity<List<CouponListRes>> myCouponList(
            @RequestParam Long courseId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long userId = user.getId();

        List<CouponListRes> couponListRes = couponListService.myCoupon(userId, courseId);

        return ResponseEntity.ok().body(couponListRes);
    }

    @GetMapping("/all")
    public ResponseEntity<List<CouponDetailRes>> getAllCoupons() {
        List<CouponDetailRes> result = couponListService.findAllCoupons();
        return ResponseEntity.ok(result);
    }

}
