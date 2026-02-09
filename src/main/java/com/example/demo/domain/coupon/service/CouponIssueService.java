package com.example.demo.domain.coupon.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.coupon.entity.Coupon;
import com.example.demo.domain.coupon.entity.CouponCart;
import com.example.demo.domain.coupon.repository.CouponCartRepository;
import com.example.demo.domain.coupon.repository.CouponRepository;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CouponIssueService {

    private final CouponCartRepository couponCartRepository;
    private final CouponRepository couponRepository;
    private final UserRepository userRepository;

    public void welcomeCoupon(Long userId) {
        Long couponId = 1L;
        issueCoupon(userId, couponId);
    }

    @Transactional
    public void issueCoupon(Long userId, Long couponId) {
        // 1) 존재 검증
        userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COUPON_NOT_FOUND));

        // 2) 중복 체크
        boolean couponExist = couponCartRepository.existsByUserIdAndCouponId(userId, couponId);
        if (couponExist) {
            throw new BusinessException(ErrorCode.EXIST_COUPON);
        }

        // 3) 저장 (유니크 위반은 예외 변환)
        try {
            couponCartRepository.save(
                    CouponCart.builder()
                            .couponId(couponId)
                            .expiredAt(coupon.getExpirationDate())
                            .userId(userId)
                            .build()
            );
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.EXIST_COUPON);
        }
    }
}
