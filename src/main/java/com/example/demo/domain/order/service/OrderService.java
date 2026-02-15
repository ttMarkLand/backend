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
import com.example.demo.domain.order.dto.*;
import com.example.demo.domain.order.entity.CourseOrderItem;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.repository.CourseOrderItemRepository;
import com.example.demo.domain.order.repository.OrderQueryRepository;
import com.example.demo.domain.order.repository.OrderRepository;
import com.example.demo.domain.order.toss.TossPaymentsClient;
import com.example.demo.domain.payment.entity.Payment;
import com.example.demo.domain.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import javax.annotation.security.RolesAllowed;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CourseOrderItemRepository courseOrderItemRepository;
    private final UserEntitlementRepository userEntitlementRepository;
    private final UserEntitlementAccessRepository userEntitlementAccessRepository;
    private final CourseRepository courseRepository;
    private final PaymentRepository paymentRepository;
    private final OrderQueryRepository orderQueryRepository;

    // QueryDSL 쿠폰 검증/사용 처리
    private final CouponCartQueryRepository couponCartQueryRepository;

    private final TossPaymentsClient tossPaymentsClient;

    private static final SecureRandom RND = new SecureRandom();

    /**
     * 주문 준비(prepare):
     * - 서버가 쿠폰/금액 확정
     * -  기존: 매번 orders + course_order_items 생성(=중복 생성 원인)
     * -  변경: 같은 유저+강의의 PENDING 주문이 있으면 재사용(UPDATE), 없으면 생성(INSERT)
     */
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

        // (핵심) 유저+강의 기준 PENDING 주문 1개로 수렴시키기
        Order order = orderRepository
                .findPendingByUserAndCourseForUpdate(
                        userId,
                        course.getId(),
                        OrderStatus.PENDING,
                        PageRequest.of(0, 1)
                )
                .stream()
                .findFirst()
                .orElse(null);

        if (order == null) {
            order = new Order();
            order.setOrderCode(generateOrderCode());
            order.setUserId(userId);
            order.setStatus(OrderStatus.PENDING);
            order.setRefundedAmount(0L);
        }

        // 쿠폰/금액은 prepare 호출마다 서버가 확정한 값으로 UPDATE
        order.setTotalAmount(totalAmount);
        order.setCouponId(couponId);
        order.setDiscountPercent(discountPercent == 0 ? null : discountPercent);
        order.setDiscountAmount(discountAmount == 0 ? null : discountAmount);
        order.setPaidAmount(paidAmount);

        Order saved = orderRepository.save(order);

        // orderItem은 없으면 생성, 있으면 재사용
        CourseOrderItem item = courseOrderItemRepository.findFirstByOrderId(saved.getId()).orElse(null);
        if (item == null) {
            item = new CourseOrderItem();
            item.setOrderId(saved.getId());
            item.setCourseId(course.getId());
            item.setOrderPrice(totalAmount);
            courseOrderItemRepository.save(item);
        } else {
            // 단일 강의 주문 가정: courseId 불일치면 데이터 이상
            if (!item.getCourseId().equals(course.getId())) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "order item course mismatch");
            }
            // 정책에 따라 갱신/유지 결정 가능(여긴 최신 금액으로 맞춤)
            item.setOrderPrice(totalAmount);
            courseOrderItemRepository.save(item);
        }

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
     * -  변경: orderCode 조회를 "for update"로 바꿔서 동시 confirm 직렬화
     * -  entitlement 히스토리는 courseOrderItemId 기준 1회만 insert(코드 + UNIQUE DDL)
     */
    @Transactional
    public OrderConfirmRes confirm(Long userId, OrderConfirmReq req) {
        if (req == null || isBlank(req.paymentKey()) || isBlank(req.orderId()) || req.amount() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "paymentKey/orderId/amount required");
        }

        // (핵심) 주문 row 락
        Order order = orderRepository.findByOrderCodeForUpdate(req.orderId())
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

        // 이미 구매 방어 (토스 confirm 호출 전에 막아야 "과금" 자체를 막음)
        if (userEntitlementAccessRepository.findByCourseIdAndUserId(courseId, userId).isPresent()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "already purchased");
        }

        // 쿠폰은 여기서는 "재검증만" (USED로 바꾸지 않음)
        if (order.getCouponId() != null) {
            LocalDateTime now = LocalDateTime.now();

            couponCartQueryRepository.findUsableCouponCart(userId, order.getCouponId(), courseId, now)
                    .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "coupon not usable"));
        }

        TossPaymentsClient.TossConfirmRes tossRes = null;

        try {
            // Toss confirm 호출(외부)
            tossRes = tossPaymentsClient.confirm(req);

            if (tossRes == null || tossRes.totalAmount() == null || !tossRes.totalAmount().equals(req.amount())) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "toss confirm invalid response");
            }

            // 주문 확정
            order.setStatus(OrderStatus.PAID);
            order.setPaidAmount(tossRes.totalAmount());
            orderRepository.save(order);

            // 쿠폰 USED 처리(결제 승인 성공 후에만)
            if (order.getCouponId() != null) {
                LocalDateTime now = LocalDateTime.now();

                long updated = couponCartQueryRepository.markUsedIfUnused(userId, order.getCouponId(), now);
                if (updated == 0) {
                    // 여기서 실패하면 결제는 승인됐는데 쿠폰이 못 쓰는 상태일 수 있으니 -> 보상취소 대상
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "coupon already used");
                }
            }
            //  Payment 적재
            String paymentKey = tossRes.paymentKey();
            if (isBlank(paymentKey)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "missing paymentKey");
            }

            boolean exists = paymentRepository.existsByProviderPaymentId(paymentKey);
            if (!exists) {
                paymentRepository.save(
                        Payment.builder()
                                .orderId(order.getId())
                                .provider("toss")
                                .amount(tossRes.totalAmount())
                                .status(tossRes.status())
                                .providerPaymentId(paymentKey)
                                .completedAt(LocalDateTime.now())
                                .build()
                );
            }

            // 강의 권한 부여
            {
                LocalDateTime now = LocalDateTime.now();

                // 히스토리 중복 저장 방지: courseOrderItemId 기준 1회만
                boolean alreadyHistory = userEntitlementRepository.existsByCourseOrderItemId(item.getId());
                if (!alreadyHistory) {
                    userEntitlementRepository.save(
                            UserEntitlement.builder()
                                    .courseId(courseId)
                                    .courseOrderItemId(item.getId())
                                    .userId(userId)
                                    .status(Status.APPROVED)
                                    .build()
                    );
                }

                // 현재 활성 권한 upsert
                boolean alreadyGrantedForThisOrderItem =
                        userEntitlementAccessRepository.findByCourseOrderItemId(item.getId()).isPresent();

                if (!alreadyGrantedForThisOrderItem) {
                    userEntitlementAccessRepository.findByCourseIdAndUserId(courseId, userId)
                            .ifPresentOrElse(
                                    existing -> {
                                        existing.setCourseOrderItemId(item.getId());
                                        existing.setGrantedAt(now);
                                        userEntitlementAccessRepository.save(existing);
                                    },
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

        } catch (RuntimeException e) {
            // 보상 취소(결제 승인까지 성공했는데, DB 처리 중 실패하면 "결제는 됐는데 권한/쿠폰/주문이 꼬이는" 최악 방지)
            // TossPaymentsClient에 cancel(paymentKey, reason) 같은 메서드가 있어야 함.
            if (tossRes != null && !isBlank(tossRes.paymentKey())) {
                try {
                    // 예: tossPaymentsClient.cancel(tossRes.paymentKey(), "confirm tx failed");
                    tossPaymentsClient.cancel(tossRes.paymentKey(), "confirm tx failed");
                } catch (Exception cancelEx) {
                    // 여기서 취소까지 실패하면 운영상 가장 위험한 케이스라 로그는 반드시 남겨야 함
                    // (로깅 프레임워크 쓰면 log.error(...) 권장)
                    System.err.println("[order.confirm] toss cancel failed: " + cancelEx.getMessage());
                }
            }
            throw e;
        }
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

    @Transactional
    public void fail(Long userId, OrderFailReq req) {
        if (req == null || isBlank(req.orderId())) return;

        Order order = orderRepository.findByOrderCodeForUpdate(req.orderId())
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "order not found"));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "not your order");
        }

        if (order.getStatus() == OrderStatus.PAID) return;
        if (order.getStatus() == OrderStatus.FAILED) return;
        if (order.getStatus() != OrderStatus.PENDING) return;

        // 1) 주문 실패 처리
        order.setStatus(OrderStatus.FAILED);

        // 2) 여기서 payment 실패 로그 적재 (같은 TX 안에서 같이 커밋)
        // OrderFailReq에 paymentKey가 있다면 그걸 쓰는 게 가장 깔끔함
        String paymentKey = null;

        Long amount = order.getPaidAmount() != null ? order.getPaidAmount()
                : (order.getTotalAmount() != null ? order.getTotalAmount() : 0L);

        // (권장) fail이 여러 번 호출돼도 중복 insert 방지
        if (!isBlank(paymentKey)) {
            if (!paymentRepository.existsByProviderPaymentId(paymentKey)) {
                paymentRepository.save(
                        Payment.builder()
                                .orderId(order.getId())
                                .provider("toss")
                                .amount(amount)
                                .status("FAILED")                 // 너의 도메인 값으로 통일 추천
                                .providerPaymentId(paymentKey)
                                .failedAt(LocalDateTime.now())
                                .build()
                );
            }
        } else {
            // paymentKey가 없으면 중복 방지 기준이 애매함 → 최소한 orderId+FAILED로 막는 메서드 하나 두는 걸 추천
            // if (!paymentRepository.existsByOrderIdAndStatus(order.getId(), "FAILED")) { ... }
            paymentRepository.save(
                    Payment.builder()
                            .orderId(order.getId())
                            .provider("toss")
                            .amount(amount)
                            .status("FAILED")
                            .failedAt(LocalDateTime.now())
                            .build()
            );
        }

        // 3) 주문 저장
        orderRepository.save(order);
    }

    @RolesAllowed("ROLE_ADMIN")
    @Transactional(readOnly = true)
    public Page<OrderListRes> getOrderList(SearchFilterReq req, Pageable pageable) {

        // 1) Order 페이징 조회
        Page<Order> page = orderQueryRepository.searchOrders(req, pageable);
        List<Order> orders = page.getContent();

        // 빈 페이지면 바로 반환
        if (orders.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, page.getTotalElements());
        }

        // 2) orderIds 추출
        List<Long> orderIds = orders.stream().map(Order::getId).toList();

        // 3) Payment를 한 번에 조회 (N+1 방지)
        List<Payment> payments = paymentRepository.findByOrderIdIn(orderIds);

        // 4) 주문당 대표 Payment 1건 선택
        //    기준은 너가 정해야 함: (예) paidAt 최신 1건
        Map<Long, Payment> paymentByOrderId = new HashMap<>();
        for (Payment p : payments) {
            Long oid = p.getOrderId();
            Payment prev = paymentByOrderId.get(oid);

            if (prev == null) {
                paymentByOrderId.put(oid, p);
                continue;
            }

            // 최신 paidAt 우선 (paidAt이 null일 수도 있으면 null 처리)
            LocalDateTime prevTime = prev.getCompletedAt() != null ? prev.getCompletedAt() : prev.getRequestedAt();
            LocalDateTime curTime = p.getCompletedAt() != null ? p.getCompletedAt() : p.getRequestedAt();


            boolean curIsNewer =
                    prevTime == null ? (curTime != null) :
                            (curTime != null && curTime.isAfter(prevTime));

            if (curIsNewer) {
                paymentByOrderId.put(oid, p);
            }
        }

        // 5) OrderListRes 조립
        List<OrderListRes> content = orders.stream()
                .map(o -> {
                    Payment pay = paymentByOrderId.get(o.getId());

                    return new OrderListRes(
                            o.getOrderCode(),
                            o.getUserId(),
                            o.getStatus(),
                            o.getOrderedAt(),

                            o.getTotalAmount(),
                            o.getDiscountAmount(),
                            o.getPaidAmount(),

                            o.getCouponId(),
                            o.getDiscountPercent(),

                            pay == null ? null : String.valueOf(pay.getProvider()),
                            pay == null ? null : String.valueOf(pay.getStatus()),
                            pay == null ? null : pay.getCompletedAt()
                    );
                })
                .toList();

        return new PageImpl<>(content, pageable, page.getTotalElements());


    }

}
