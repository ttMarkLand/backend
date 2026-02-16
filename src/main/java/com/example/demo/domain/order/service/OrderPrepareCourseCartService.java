package com.example.demo.domain.order.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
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
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderPrepareCourseCartService {

    private static final String ORDER_TYPE_CART = "CART";

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    private final CourseRepository courseRepository;
    private final UserEntitlementAccessRepository userEntitlementAccessRepository;

    @Transactional
    public OrderPrepareRes prepare(Long userId, CartOrderPrepareReq req) {
        if (req == null || req.courseIds() == null || req.courseIds().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "courseIds required");
        }

        if (req.couponId() != null) {
            // 현재 쿠폰 정책/쿼리가 "특정 강의" 기준이라 장바구니 전체 적용을 바로 지원하면 꼬임
            throw new BusinessException(ErrorCode.BAD_REQUEST, "cart coupon not supported yet");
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

        // 이미 구매 강의 포함되면 prepare 단계에서 차단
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

        long paidAmount = totalAmount; // 현재 쿠폰 미지원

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
        order.setCouponId(null);
        order.setDiscountPercent(null);
        order.setDiscountAmount(null);
        order.setPaidAmount(paidAmount);

        Order saved = orderRepository.save(order);

        // ✅ 핵심: 기존 아이템을 "bulk delete"로 확실히 삭제
        // - 기존 파생쿼리 deleteByOrderId가 DELETE를 안 날리는 문제가 있었음
        // - @Modifying + @Query delete 로 강제 실행
        orderItemRepository.deleteByOrderId(saved.getId());

        // ✅ bulk delete 후에는 영속성 컨텍스트/DB 상태를 확실히 맞추기 위해 flush 권장
        // (같은 트랜잭션에서 바로 insert 이어가므로 안전장치)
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

        // courseId는 장바구니라 null로 반환(프론트에서 의존하면 CartRes 분리)
        return new OrderPrepareRes(saved.getOrderCode(), saved.getPaidAmount(), orderName, null, null);
    }

    private static String buildCartOrderName(List<Course> courses) {
        if (courses.isEmpty()) return "장바구니 결제";
        String first = courses.get(0).getCourseName() != null ? courses.get(0).getCourseName() : "강의";
        if (courses.size() == 1) return first;
        return first + " 외 " + (courses.size() - 1) + "개";
    }

    private static String buildCartScopeKey(List<Long> sortedCourseIds) {
        // 길이 제한(100) 안전하게 해시 사용
        String joined = sortedCourseIds.toString(); // e.g. [1,2,3]
        String hex = sha256Hex(joined);
        return "CART:" + hex; // "CART:" + 64hex = 69 chars
    }

    private static String sha256Hex(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : dig) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            // 해시 실패는 사실상 런타임 환경 문제
            throw new RuntimeException(e);
        }
    }

    private static String generateOrderCode50() {
        // 여기서는 간단 버전(충돌 확률 낮지만, 기존처럼 SecureRandom 기반이면 더 좋음)
        String t = Long.toString(System.currentTimeMillis(), 36);
        String r = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String code = "ord_" + t + "_" + r;
        return (code.length() > 50) ? code.substring(0, 50) : code;
    }
}
