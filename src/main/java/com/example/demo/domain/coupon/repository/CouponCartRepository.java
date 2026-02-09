package com.example.demo.domain.coupon.repository;

import com.example.demo.domain.coupon.entity.CouponCart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponCartRepository extends JpaRepository<CouponCart, Long> {

    boolean existsByUserIdAndCouponId(Long userId, Long couponId);
}
