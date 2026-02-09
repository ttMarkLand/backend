package com.example.demo.domain.coupon.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.coupon.dto.CouponCreateReq;
import com.example.demo.domain.coupon.service.CouponCreateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/coupon")
public class CouponCreateController {

    private final CouponCreateService couponCreateService;

    @PostMapping("/create")
    public ResponseEntity<Void> create(
            @RequestBody CouponCreateReq req,
            @AuthenticationPrincipal CustomUserDetails user
            ){

        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long id = user.getId();
        couponCreateService.create(req, id);

        return ResponseEntity.ok().build();
    }
}
