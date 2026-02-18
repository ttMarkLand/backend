package com.example.demo.domain.order.repository;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.course.entity.QCourse;
import com.example.demo.domain.order.dto.SearchFilterReq;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.entity.QOrder;
import com.example.demo.domain.order.entity.QOrderItem;
import com.example.demo.domain.payment.entity.QPayment;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderQueryRepository {

        private final JPAQueryFactory queryFactory;

        public Page<Order> searchOrders(
                        SearchFilterReq req,
                        Pageable pageable) {
                QOrder qo = QOrder.order;
                QPayment qp = QPayment.payment;
                BooleanBuilder where = new BooleanBuilder();

                if (req.orderCode() != null && !req.orderCode().isBlank()) {
                        where.and(qo.orderCode.contains(req.orderCode()));
                }

                if (req.from() != null)
                        where.and(qo.orderedAt.goe(req.from()));
                if (req.to() != null)
                        where.and(qo.orderedAt.loe(req.to()));

                if (req.status() != null && !req.status().isBlank()) {
                        where.and(qo.status.eq(OrderStatus.valueOf(req.status())));
                }

                if (req.provider() != null && !req.provider().isBlank()) {
                        where.and(
                                        JPAExpressions.selectOne()
                                                        .from(qp)
                                                        .where(qp.order.id.eq(qo.id)
                                                                        .and(qp.provider.eq(req.provider())))
                                                        .exists());
                }


                OrderSpecifier<?>[] orderSpecifiers = buildAdminOrderSpecifiers(pageable, qo, qp);

                List<Order> content = queryFactory
                                .selectFrom(qo)
                                .where(where)
                                .orderBy(orderSpecifiers)
                                .offset(pageable.getOffset())
                                .limit(pageable.getPageSize())
                                .fetch();

                Long total = queryFactory
                                .select(qo.count())
                                .from(qo)
                                .where(where)
                                .fetchOne();

                return new PageImpl<>(content, pageable, total == null ? 0 : total);
        }

        private OrderSpecifier<?>[] buildAdminOrderSpecifiers(Pageable pageable, QOrder qo, QPayment qp) {

                // order별 최신 payment.requestedAt
                Expression<LocalDateTime> latestRequestedAt =
                        JPAExpressions.select(qp.requestedAt.max())
                                .from(qp)
                                .where(qp.orderId.eq(qo.id));

                // order별 최신 payment.completedAt
                Expression<LocalDateTime> latestCompletedAt =
                        JPAExpressions.select(qp.completedAt.max())
                                .from(qp)
                                .where(qp.orderId.eq(qo.id));

                if (pageable.getSort().isEmpty()) {
                        return new OrderSpecifier<?>[] {
                                new OrderSpecifier<>(com.querydsl.core.types.Order.DESC, latestRequestedAt, OrderSpecifier.NullHandling.NullsLast),
                                qo.id.desc()
                        };
                }

                List<OrderSpecifier<?>> specs = new ArrayList<>();

                pageable.getSort().forEach(s -> {
                        com.querydsl.core.types.Order dir = s.isAscending()
                                ? com.querydsl.core.types.Order.ASC
                                : com.querydsl.core.types.Order.DESC;

                        switch (s.getProperty()) {
                                case "requestedAt" -> specs.add(
                                        new OrderSpecifier<>(dir, latestRequestedAt, OrderSpecifier.NullHandling.NullsLast)
                                );
                                case "paidAt", "completedAt" -> specs.add(
                                        new OrderSpecifier<>(dir, latestCompletedAt, OrderSpecifier.NullHandling.NullsLast)
                                );
                                case "orderedAt" -> specs.add(new OrderSpecifier<>(dir, qo.orderedAt));
                                case "paidAmount" -> specs.add(new OrderSpecifier<>(dir, qo.paidAmount));
                                case "totalAmount" -> specs.add(new OrderSpecifier<>(dir, qo.totalAmount));
                                default -> specs.add(new OrderSpecifier<>(com.querydsl.core.types.Order.DESC, latestRequestedAt, OrderSpecifier.NullHandling.NullsLast));
                        }
                });

                // tie-breaker
                specs.add(qo.id.desc());

                return specs.toArray(new OrderSpecifier[0]);
        }



        public Page<Order> findMyOrders(
                        Long userId,
                        List<OrderStatus> statuses,
                        String searchKeyword,
                        LocalDateTime from,
                        LocalDateTime to,
                        Pageable pageable) {
                QOrder qo = QOrder.order;
                QOrderItem qoi = QOrderItem.orderItem;
                QCourse qc = QCourse.course;

                BooleanBuilder where = new BooleanBuilder();
                where.and(qo.userId.eq(userId));
                where.and(statusIn(qo, statuses));
                where.and(keywordPredicate(qo, qoi, qc, searchKeyword));

                // 날짜 범위 필터링 추가
                if (from != null) {
                        where.and(qo.orderedAt.goe(from));
                }
                if (to != null) {
                        where.and(qo.orderedAt.loe(to));
                }

                // 동적 정렬 처리
                OrderSpecifier<?>[] orderSpecifiers = buildOrderSpecifiers(qo, pageable);

                List<Order> content = queryFactory
                                .selectFrom(qo)
                                .where(where)
                                .orderBy(orderSpecifiers)
                                .offset(pageable.getOffset())
                                .limit(pageable.getPageSize())
                                .fetch();

                Long total = queryFactory
                                .select(qo.count())
                                .from(qo)
                                .where(where)
                                .fetchOne();

                return new PageImpl<>(content, pageable, total == null ? 0 : total);
        }

        private BooleanExpression statusIn(QOrder qo, List<OrderStatus> statuses) {
                return (statuses == null || statuses.isEmpty()) ? null : qo.status.in(statuses);
        }

        private BooleanExpression keywordPredicate(QOrder qo, QOrderItem qoi, QCourse qc, String keyword) {
                if (!StringUtils.hasText(keyword))
                        return null;

                // 1) 주문번호(orderCode) 검색
                BooleanExpression byOrderCode = qo.orderCode.containsIgnoreCase(keyword);

                // 2) 강의명(course.courseName) 검색: 해당 주문(orderId)에 속한 강의 아이템이 존재하는지 exists
                BooleanExpression byCourseNameExists = JPAExpressions
                                .selectOne()
                                .from(qoi)
                                .join(qoi.course, qc)
                                .where(
                                                qoi.orderId.eq(qo.id)
                                                                .and(qc.courseName.containsIgnoreCase(keyword)))
                                .exists();

                return byOrderCode.or(byCourseNameExists);
        }

        /**
         * Pageable의 Sort 정보를 기반으로 OrderSpecifier 배열 생성
         *
         * @param qo       QOrder 엔티티
         * @param pageable Pageable 객체
         * @return OrderSpecifier 배열
         */
        private OrderSpecifier<?>[] buildOrderSpecifiers(QOrder qo, Pageable pageable) {
                if (pageable.getSort().isEmpty()) {
                        // 정렬 정보가 없으면 기본값: orderedAt DESC
                        return new OrderSpecifier<?>[] { qo.orderedAt.desc() };
                }

                return pageable.getSort().stream()
                                .map(order -> {
                                        com.querydsl.core.types.Order direction = order.isAscending()
                                                        ? com.querydsl.core.types.Order.ASC
                                                        : com.querydsl.core.types.Order.DESC;

                                        return switch (order.getProperty()) {
                                                case "orderedAt" -> new OrderSpecifier<>(direction, qo.orderedAt);
                                                case "paidAmount" -> new OrderSpecifier<>(direction, qo.paidAmount);
                                                default -> new OrderSpecifier<>(direction, qo.orderedAt);
                                        };
                                })
                                .toArray(OrderSpecifier[]::new);
        }

}
