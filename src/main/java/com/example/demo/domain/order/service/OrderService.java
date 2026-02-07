package com.example.demo.domain.order.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.base.enums.Status;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.coupon.entity.Coupon;
import com.example.demo.domain.coupon.entity.CouponCart;
import com.example.demo.domain.coupon.repository.CouponCartQueryRepository;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.course.repository.CourseRepository;
import com.example.demo.domain.entitlement.entity.UserEntitlement;
import com.example.demo.domain.entitlement.entity.UserEntitlementAccess;
import com.example.demo.domain.entitlement.repository.UserEntitlementAccessRepository;
import com.example.demo.domain.entitlement.repository.UserEntitlementRepository;
import com.example.demo.domain.order.dto.OrderConfirmReq;
import com.example.demo.domain.order.dto.OrderConfirmRes;
import com.example.demo.domain.order.dto.OrderPrepareReq;
import com.example.demo.domain.order.dto.OrderPrepareRes;
import com.example.demo.domain.order.entity.CourseOrderItem;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.repository.CourseOrderItemRepository;
import com.example.demo.domain.order.repository.OrderRepository;
import com.example.demo.domain.order.toss.TossPaymentsClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CourseOrderItemRepository courseOrderItemRepository;
    private final UserEntitlementRepository userEntitlementRepository;
    private final UserEntitlementAccessRepository userEntitlementAccessRepository;

    private final CourseRepository courseRepository;

    //  QueryDSL 쿠폰 검증/사용 처리
    private final CouponCartQueryRepository couponCartQueryRepository;

    private final TossPaymentsClient tossPaymentsClient;

    private static final SecureRandom RND = new SecureRandom();

    /**
     * 주문 준비:
     * - 서버가 쿠폰/금액 확정
     * - orders + course_order_items 생성
     * - orderCode 발급(=Toss orderId)
     */
    @Transactional
    public OrderPrepareRes prepare(Long userId, OrderPrepareReq req) {
        if (req == null || req.courseId() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "courseId required");
        }

        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));

        Long totalAmount = course.getPrice(); // 단일 강의 주문 가정
        if (totalAmount == null || totalAmount < 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid course price");
        }

        Long couponId = req.couponId();
        Long discountPercent = 0L;
        Long discountAmount = 0L;

        // ✅ TODO(1) 구현: "이 유저가 이 쿠폰을 보유했고, 미사용이고, 기간/강의 적용 가능한지" 검증
        if (couponId != null) {
            LocalDateTime now = LocalDateTime.now();

            CouponCart cart = couponCartQueryRepository
                    .findUsableCouponCart(userId, couponId, course.getId(), now)
                    .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "coupon not usable"));

            Coupon coupon = cart.getCoupon(); // fetchJoin으로 coupon 로딩됨

            Integer pct = coupon.getDiscount(); // 정률 할인(1~100)
            if (pct == null || pct < 1 || pct > 100) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid coupon discount");
            }

            discountPercent = pct.longValue();
            discountAmount = Math.round(totalAmount * (discountPercent / 100.0));
        }

        long paidAmount = Math.max(0L, totalAmount - discountAmount);

        Order order = new Order();
        order.setOrderCode(generateOrderCode());
        order.setUserId(userId);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(totalAmount);

        order.setCouponId(couponId);
        order.setDiscountPercent(discountPercent == 0 ? null : discountPercent);
        order.setDiscountAmount(discountAmount == 0 ? null : discountAmount);

        order.setPaidAmount(paidAmount);
        order.setRefundedAmount(0L);

        Order saved = orderRepository.save(order);

        CourseOrderItem item = new CourseOrderItem();
        item.setOrderId(saved.getId());
        item.setCourseId(course.getId());
        item.setOrderPrice(totalAmount); // 결제 당시 가격(정가 기준)
        courseOrderItemRepository.save(item);

        String orderName = course.getCourseName() != null ? course.getCourseName() : "강의 결제";

        return new OrderPrepareRes(
                saved.getOrderCode(),
                saved.getPaidAmount(),
                orderName,
                course.getId(),
                couponId
        );
    }

    /**
     * 결제 승인(confirm):
     * - orderId(=orderCode)로 주문 조회
     * - amount 위변조 검증(주문.paidAmount와 동일해야 함)
     * - (쿠폰 있으면) 결제 직전 재검증 + UNUSED -> USED 원자적 처리
     * - Toss confirm 호출
     * - 성공 시 주문 상태 갱신
     */
    @Transactional
    public OrderConfirmRes confirm(Long userId, OrderConfirmReq req) {
        if (req == null || isBlank(req.paymentKey()) || isBlank(req.orderId()) || req.amount() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "paymentKey/orderId/amount required");
        }

        Order order = orderRepository.findByOrderCode(req.orderId())
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "order not found"));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "not your order");
        }

        // 이미 결제 완료면 idempotent 처리
        if (order.getStatus() == OrderStatus.PAID) {
            return new OrderConfirmRes(order.getOrderCode(), req.paymentKey(), "ALREADY_PAID", order.getPaidAmount());
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "order is not pending");
        }

        Long expected = order.getPaidAmount();
        if (expected == null) throw new BusinessException(ErrorCode.INTERNAL_ERROR, "paidAmount missing");

        if (!expected.equals(req.amount())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "amount mismatch");
        }

        // 주문 아이템에서 courseId 확보(쿠폰 재검증에 필요)
        CourseOrderItem item = courseOrderItemRepository.findFirstByOrderId(order.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_ERROR, "order item missing"));

        Long courseId = item.getCourseId();


        if (order.getCouponId() != null) {
            LocalDateTime now = LocalDateTime.now();

            // 1) 결제 직전에도 유효한지(기간/강의제한/미사용/소유) 재검증
            couponCartQueryRepository.findUsableCouponCart(userId, order.getCouponId(), courseId, now)
                    .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "coupon not usable"));

            // 2) UNUSED -> USED 원자적 업데이트(중복 사용 방지)
            long updated = couponCartQueryRepository.markUsedIfUnused(userId, order.getCouponId(), now);
            if (updated == 0) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "coupon already used");
            }
        }

        // Toss confirm 호출
        TossPaymentsClient.TossConfirmRes tossRes = tossPaymentsClient.confirm(req);

        if (tossRes == null || tossRes.totalAmount() == null || !tossRes.totalAmount().equals(req.amount())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "toss confirm invalid response");
        }

        // 주문 확정
        order.setStatus(OrderStatus.PAID);
        order.setPaidAmount(tossRes.totalAmount());
        orderRepository.save(order);

        // 강의 권한 부여
        {
            LocalDateTime now = LocalDateTime.now();

            // 1) 히스토리 저장 (매 결제마다 누적)
            userEntitlementRepository.save(
                    UserEntitlement.builder()
                            .courseId(courseId)
                            .courseOrderItemId(item.getId())
                            .userId(userId)
                            .status(Status.APPROVED)
                            .build()
            );

            // 2) 현재 활성 권한 upsert
            //    - 같은 orderItem로 이미 만들어졌으면(재호출/중복) 그냥 패스
            boolean alreadyGrantedForThisOrderItem =
                    userEntitlementAccessRepository.findByCourseOrderItemId(item.getId()).isPresent();

            if (!alreadyGrantedForThisOrderItem) {
                userEntitlementAccessRepository.findByCourseIdAndUserId(courseId, userId)
                        .ifPresentOrElse(
                                // 이미 같은 강의 접근권한이 있으면: 최신 결제 기준으로 갱신(재구매/업그레이드 대비)
                                existing -> {
                                    existing.setCourseOrderItemId(item.getId());
                                    existing.setGrantedAt(now);
                                    userEntitlementAccessRepository.save(existing);
                                },
                                // 없으면: 신규 생성
                                () -> userEntitlementAccessRepository.save(
                                        UserEntitlementAccess.builder()
                                                .courseId(courseId)
                                                .courseOrderItemId(item.getId())
                                                .userId(userId)
                                                .grantedAt(now)
                                                .build()
                                )
                        );
            }
        }


        return new OrderConfirmRes(order.getOrderCode(), tossRes.paymentKey(), tossRes.status(), tossRes.totalAmount());
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /**
     * Toss orderId 규격에 맞춘 orderCode 생성 (영문/숫자/_-)
     * 길이 6~64 권장.
     */
    private String generateOrderCode() {
        String t = Long.toString(System.currentTimeMillis(), 36);
        String r = Long.toString(Math.abs(RND.nextLong()), 36);
        String code = "ord_" + t + "_" + r;
        if (code.length() > 64) code = code.substring(0, 64);
        return code;
    }
}
