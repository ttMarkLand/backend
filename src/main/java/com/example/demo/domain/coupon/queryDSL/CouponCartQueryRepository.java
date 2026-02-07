package com.example.demo.domain.coupon.queryDSL;

import com.example.demo.base.enums.CouponStatus;
import com.example.demo.domain.coupon.dto.CouponListRes;
import com.example.demo.domain.coupon.entity.QCoupon;
import com.example.demo.domain.coupon.entity.QCouponCart;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Repository
public class CouponCartQueryRepository {

    private final JPAQueryFactory queryFactory;

    public List<CouponListRes> findMyAvailableCoupons(Long userId, Long courseId, LocalDateTime now) {
        QCouponCart couponCart = QCouponCart.couponCart;
        QCoupon coupon = QCoupon.coupon;

        return queryFactory
                .select(Projections.constructor(
                        CouponListRes.class,
                        coupon.id,
                        couponCart.id,
                        coupon.couponName,
                        coupon.discount
                ))
                .from(couponCart)
                .join(couponCart.coupon, coupon)
                .where(
                        couponCart.userId.eq(userId),
                        couponCart.status.eq(CouponStatus.UNUSED),
                        coupon.startDate.loe(now),
                        coupon.expirationDate.goe(now),
                        coupon.courseId.isNull().or(coupon.courseId.eq(courseId))
                )
                .orderBy(coupon.expirationDate.asc())
                .fetch();
    }
}