package com.example.demo.domain.order.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.coupon.entity.Coupon;
import com.example.demo.domain.coupon.entity.CouponCart;
import com.example.demo.domain.coupon.repository.CouponCartQueryRepository;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.course.repository.CourseRepository;
import com.example.demo.domain.entitlement.repository.UserEntitlementAccessRepository;
import com.example.demo.domain.order.dto.OrderPrepareReq;
import com.example.demo.domain.order.dto.OrderPrepareRes;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.entity.OrderItem;
import com.example.demo.domain.order.repository.OrderItemRepository;
import com.example.demo.domain.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderPrepareCourseService {

    private static final SecureRandom RND = new SecureRandom();
    private static final String ORDER_TYPE_COURSE = "COURSE";

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    private final CourseRepository courseRepository;
    private final UserEntitlementAccessRepository userEntitlementAccessRepository;
    private final CouponCartQueryRepository couponCartQueryRepository;

    @Transactional
    public OrderPrepareRes prepare(Long userId, OrderPrepareReq req) {
        if (req == null || req.courseId() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "courseId required");
        }

        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));

        if (userEntitlementAccessRepository.findByCourseIdAndUserId(course.getId(), userId).isPresent()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "already purchased");
        }

        Long totalAmount = course.getPrice();
        if (totalAmount == null || totalAmount < 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid course price");
        }

        Long couponId = req.couponId();
        Long discountPercent = 0L;
        Long discountAmount = 0L;

        if (couponId != null) {
            LocalDateTime now = LocalDateTime.now();
            CouponCart cart = couponCartQueryRepository
                    .findUsableCouponCart(userId, couponId, course.getId(), now)
                    .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "coupon not usable"));

            Coupon coupon = cart.getCoupon();
            Integer pct = coupon.getDiscount();
            if (pct == null || pct < 1 || pct > 100) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid coupon discount");
            }
            discountPercent = pct.longValue();
            discountAmount = Math.round(totalAmount * (discountPercent / 100.0));
        }

        long paidAmount = Math.max(0L, totalAmount - discountAmount);

        String scopeKey = "COURSE:" + course.getId();

        Order order = orderRepository
                .findPendingByUserAndScopeKeyForUpdate(
                        userId,
                        ORDER_TYPE_COURSE,
                        scopeKey,
                        OrderStatus.PENDING,
                        PageRequest.of(0, 1)
                )
                .stream()
                .findFirst()
                .orElse(null);

        if (order == null) {
            order = new Order();
            order.setOrderCode(generateOrderCode50());
            order.setUserId(userId);
            order.setStatus(OrderStatus.PENDING);
            order.setRefundedAmount(0L);
        }

        order.setOrderType(ORDER_TYPE_COURSE);
        order.setScopeKey(scopeKey);

        order.setTotalAmount(totalAmount);
        order.setCouponId(couponId);
        order.setDiscountPercent(discountPercent == 0 ? null : discountPercent);
        order.setDiscountAmount(discountAmount == 0 ? null : discountAmount);
        order.setPaidAmount(paidAmount);

        Order saved = orderRepository.save(order);

        OrderItem item = orderItemRepository.findFirstByOrderId(saved.getId()).orElse(null);
        if (item == null) {
            item = new OrderItem();
            item.setOrderId(saved.getId());
            item.setCourseId(course.getId());
            item.setMentoringPostId(null);
        } else {
            if (item.getCourseId() == null || !item.getCourseId().equals(course.getId())) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "order item course mismatch");
            }
            if (item.getMentoringPostId() != null) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "order item mentoringPostId should be null");
            }
        }

        item.setQty(1);
        item.setUnitPrice(totalAmount);
        item.setLineAmount(totalAmount);
        orderItemRepository.save(item);

        String orderName = course.getCourseName() != null ? course.getCourseName() : "강의 결제";

        return new OrderPrepareRes(saved.getOrderCode(), saved.getPaidAmount(), orderName, course.getId(), couponId);
    }

    private String generateOrderCode50() {
        String t = Long.toString(System.currentTimeMillis(), 36);
        String r = Long.toString(Math.abs(RND.nextLong()), 36);
        String code = "ord_" + t + "_" + r;
        return (code.length() > 50) ? code.substring(0, 50) : code;
    }
}
