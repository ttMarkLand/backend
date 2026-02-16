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
import com.example.demo.domain.order.dto.CartOrderPrepareReq;
import com.example.demo.domain.order.dto.OrderPrepareRes;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.entity.OrderItem;
import com.example.demo.domain.order.repository.OrderItemRepository;
import com.example.demo.domain.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderPrepareCourseCartService {

    private static final String ORDER_TYPE_CART = "CART";

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    private final CourseRepository courseRepository;
    private final UserEntitlementAccessRepository userEntitlementAccessRepository;
    private final CouponCartQueryRepository couponCartQueryRepository;

    @Transactional
    public OrderPrepareRes prepare(Long userId, CartOrderPrepareReq req) {
        if (req == null || req.courseIds() == null || req.courseIds().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "courseIds required");
        }

        // 중복 제거 + 정렬(스코프키 안정화)
        List<Long> courseIds = req.courseIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();

        if (courseIds.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "courseIds required");
        }

        // 강의 조회
        List<Course> courses = courseRepository.findAllById(courseIds);
        if (courses.size() != courseIds.size()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "some courses not found");
        }

        // id->Course 맵
        Map<Long, Course> courseMap = courses.stream()
                .collect(Collectors.toMap(Course::getId, c -> c));

        // 이미 구매 강의 포함되면 차단
        for (Long courseId : courseIds) {
            if (userEntitlementAccessRepository.findByCourseIdAndUserId(courseId, userId).isPresent()) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "already purchased course in cart");
            }
        }

        long totalAmount = 0L;
        for (Course c : courses) {
            Long price = c.getPrice();
            if (price == null || price < 0) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid course price");
            }
            totalAmount += price;
        }

        // ===== 쿠폰 적용 (강의별 쿠폰 0~1개) =====
        long totalDiscountAmount = 0L;

        List<CartOrderPrepareReq.CourseCouponReq> courseCoupons =
                (req.courseCoupons() == null) ? List.of() : req.courseCoupons();

        // 같은 courseId에 쿠폰 여러개 들어오면 차단
        Set<Long> seenCourseIds = new HashSet<>();

        LocalDateTime now = LocalDateTime.now();

        for (CartOrderPrepareReq.CourseCouponReq cc : courseCoupons) {
            if (cc == null) continue;

            Long courseId = cc.courseId();
            Long couponId = cc.couponId();

            if (courseId == null || couponId == null) continue;

            // 선택된 courseIds에 없는 쿠폰 매핑이면 차단
            if (!courseMap.containsKey(courseId)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "coupon courseId not in selected courseIds");
            }

            // 같은 강의에 쿠폰 2개 이상 금지
            if (!seenCourseIds.add(courseId)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "duplicate coupon for same course");
            }

            // 쿠폰 사용 가능 검증 (단일 결제에서 하던 방식 그대로)
            CouponCart cart = couponCartQueryRepository
                    .findUsableCouponCart(userId, couponId, courseId, now)
                    .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "coupon not usable"));

            Coupon coupon = cart.getCoupon();
            Integer pct = coupon.getDiscount();
            if (pct == null || pct < 1 || pct > 100) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid coupon discount");
            }

            long price = courseMap.get(courseId).getPrice();
            long discountAmount = Math.round(price * (pct / 100.0));
            totalDiscountAmount += discountAmount;
        }

        long paidAmount = Math.max(0L, totalAmount - totalDiscountAmount);

        String scopeKey = buildCartScopeKey(courseIds);

        Order order = orderRepository
                .findPendingByUserAndScopeKeyForUpdate(
                        userId,
                        ORDER_TYPE_CART,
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

        order.setOrderType(ORDER_TYPE_CART);
        order.setScopeKey(scopeKey);

        order.setTotalAmount(totalAmount);

        // 장바구니는 "쿠폰 여러개"라 order.couponId 단일 컬럼에 못 담는다.
        // => couponId는 null 유지하고, discountAmount에 총 할인만 저장(선택)
        order.setCouponId(null);
        order.setDiscountPercent(null);
        order.setDiscountAmount(totalDiscountAmount == 0 ? null : totalDiscountAmount);

        order.setPaidAmount(paidAmount);

        Order saved = orderRepository.save(order);

        // 기존 아이템 정리 후 다시 생성
        orderItemRepository.deleteByOrderId(saved.getId());
        orderItemRepository.flush();

        for (Course c : courses) {
            OrderItem item = new OrderItem();
            item.setOrderId(saved.getId());
            item.setCourseId(c.getId());
            item.setMentoringPostId(null);

            item.setQty(1);
            item.setUnitPrice(c.getPrice());
            item.setLineAmount(c.getPrice());

            orderItemRepository.save(item);
        }

        String orderName = buildCartOrderName(courses);

        // couponId는 장바구니 다중이라 null 반환 (프론트는 courseCoupons로 관리)
        return new OrderPrepareRes(saved.getOrderCode(), saved.getPaidAmount(), orderName, null, null);
    }

    private static String buildCartOrderName(List<Course> courses) {
        if (courses.isEmpty()) return "장바구니 결제";
        String first = courses.get(0).getCourseName() != null ? courses.get(0).getCourseName() : "강의";
        if (courses.size() == 1) return first;
        return first + " 외 " + (courses.size() - 1) + "개";
    }

    private static String buildCartScopeKey(List<Long> sortedCourseIds) {
        String joined = sortedCourseIds.toString(); // e.g. [1,2,3]
        String hex = sha256Hex(joined);
        return "CART:" + hex;
    }

    private static String sha256Hex(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : dig) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String generateOrderCode50() {
        String t = Long.toString(System.currentTimeMillis(), 36);
        String r = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String code = "ord_" + t + "_" + r;
        return (code.length() > 50) ? code.substring(0, 50) : code;
    }
}
