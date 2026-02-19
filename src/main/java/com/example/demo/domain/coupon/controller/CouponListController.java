package com.example.demo.domain.coupon.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.coupon.dto.CouponListRes;
import com.example.demo.domain.coupon.service.CouponListService;
import com.example.demo.domain.course.dto.wish.CourseWishlistToggleRes;
import com.example.demo.domain.course.service.CourseWishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/coupon")
public class CouponListController {

    private final CouponListService couponListService;
    private final CourseWishlistService courseWishlistService;

    @GetMapping("/myList")
    public ResponseEntity<List<CouponListRes>> myCouponList(
            @RequestParam Long courseId,
            @AuthenticationPrincipal CustomUserDetails user
            ){
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long userId = user.getId();

        List<CouponListRes> couponListRes = couponListService.myCoupon(userId, courseId);

        return ResponseEntity.ok().body(couponListRes);
    }


}
