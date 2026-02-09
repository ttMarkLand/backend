package com.example.demo.domain.coupon.repository;

import com.example.demo.base.enums.CouponStatus;
import com.example.demo.domain.coupon.dto.CouponListRes;
import com.example.demo.domain.coupon.entity.CouponCart;
import com.example.demo.domain.coupon.entity.QCoupon;
import com.example.demo.domain.coupon.entity.QCouponCart;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    public Optional<CouponCart> findUsableCouponCart(Long userId, Long couponId, Long courseId, LocalDateTime now) {
        QCouponCart couponCart = QCouponCart.couponCart;
        QCoupon coupon = QCoupon.coupon;

        CouponCart cart = queryFactory
                .selectFrom(couponCart)
                .join(couponCart.coupon, coupon).fetchJoin() // coupon.discount, 기간 체크 때문에 fetchJoin
                .where(
                        couponCart.userId.eq(userId),
                        couponCart.couponId.eq(couponId),
                        couponCart.status.eq(CouponStatus.UNUSED),

                        coupon.startDate.loe(now),
                        coupon.expirationDate.goe(now),

                        coupon.courseId.isNull().or(coupon.courseId.eq(courseId))
                )
                .fetchOne();

        return Optional.ofNullable(cart);
    }

    public long markUsedIfUnused(Long userId, Long couponId, LocalDateTime now) {
        QCouponCart couponCart = QCouponCart.couponCart;

        return queryFactory
                .update(couponCart)
                .set(couponCart.status, CouponStatus.USED)
                .set(couponCart.usedAt, now)
                .where(
                        couponCart.userId.eq(userId),
                        couponCart.couponId.eq(couponId),
                        couponCart.status.eq(CouponStatus.UNUSED)
                )
                .execute();
    }
}