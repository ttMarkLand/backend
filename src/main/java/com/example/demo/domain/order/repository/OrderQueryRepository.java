package com.example.demo.domain.order.repository;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.course.entity.QCourse;
import com.example.demo.domain.order.dto.SearchFilterReq;
import com.example.demo.domain.order.entity.Order;
import com.example.demo.domain.order.entity.QCourseOrderItem;
import com.example.demo.domain.order.entity.QOrder;
import com.example.demo.domain.payment.entity.QPayment;
import com.querydsl.core.BooleanBuilder;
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

import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderQueryRepository {

    private final JPAQueryFactory queryFactory;

    public Page<Order> searchOrders(
            SearchFilterReq req,
            Pageable pageable
    ) {
        QOrder qo = QOrder.order;
        QPayment qp = QPayment.payment;
        BooleanBuilder where = new BooleanBuilder();

        if (req.orderCode() != null && !req.orderCode().isBlank()) {
            where.and(qo.orderCode.contains(req.orderCode()));
        }

        if (req.from() != null) where.and(qo.orderedAt.goe(req.from()));
        if (req.to() != null) where.and(qo.orderedAt.loe(req.to()));

        if (req.status() != null && !req.status().isBlank()) {
            where.and(qo.status.eq(OrderStatus.valueOf(req.status())));
        }

        if (req.provider() != null && !req.provider().isBlank()) {
            where.and(
                    JPAExpressions.selectOne()
                            .from(qp)
                            .where(qp.order.id.eq(qo.id)
                                    .and(qp.provider.eq(req.provider())))
                            .exists()
            );
        }

        List<Order> content = queryFactory
                .selectFrom(qo)
                .where(where)
                .orderBy(qo.orderedAt.desc())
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

    public Page<Order> findMyOrders(
            Long userId,
            List<OrderStatus> statuses,
            String searchKeyword,
            Pageable pageable
    ) {
        QOrder qo = QOrder.order;
        QCourseOrderItem qoi = QCourseOrderItem.courseOrderItem;
        QCourse qc = QCourse.course;

        BooleanBuilder where = new BooleanBuilder();
        where.and(qo.userId.eq(userId));
        where.and(statusIn(qo, statuses));
        where.and(keywordPredicate(qo, qoi, qc, searchKeyword));

        List<Order> content = queryFactory
                .selectFrom(qo)
                .where(where)
                .orderBy(qo.orderedAt.desc())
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

    private BooleanExpression keywordPredicate(QOrder qo, QCourseOrderItem qoi, QCourse qc, String keyword) {
        if (!StringUtils.hasText(keyword)) return null;

        // 1) 주문번호(orderCode) 검색
        BooleanExpression byOrderCode = qo.orderCode.containsIgnoreCase(keyword);

        // 2) 강의명(course.courseName) 검색: 해당 주문(orderId)에 속한 강의 아이템이 존재하는지 exists
        BooleanExpression byCourseNameExists = JPAExpressions
                .selectOne()
                .from(qoi)
                .join(qoi.course, qc)
                .where(
                        qoi.orderId.eq(qo.id)
                                .and(qc.courseName.containsIgnoreCase(keyword))
                )
                .exists();

        return byOrderCode.or(byCourseNameExists);
    }


}
