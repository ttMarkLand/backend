package com.example.demo.domain.course.repository;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.course.entity.QCourse;
import com.example.demo.domain.order.entity.OrderItem;
import com.example.demo.domain.order.entity.QOrderItem;
import com.example.demo.domain.order.entity.QOrder;
import com.example.demo.domain.user.entity.QUser;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * OrderItem 기준으로 사용자의 구매 강의 목록을 조회하는 QueryDSL Repository
 */
@Repository
@RequiredArgsConstructor
public class CourseQueryRepository {

    private final JPAQueryFactory queryFactory;

    /**
     * 사용자가 구매한 강의 목록 조회 (OrderItem 기준, Course만)
     *
     * @param userId   사용자 ID
     * @param statuses 주문 상태 필터 (null이면 전체)
     * @param pageable 페이징 정보
     * @return OrderItem 페이지
     */
    /**
     * ✅ 마이페이지 "내 강의" = 결제완료(PAID)만 조회
     */
    public Page<OrderItem> findMyPaidCourses(Long userId, Pageable pageable) {

        QOrderItem qoi = QOrderItem.orderItem;
        QOrder qo = QOrder.order;
        QCourse qc = QCourse.course;
        QUser qu = QUser.user;

        BooleanBuilder where = new BooleanBuilder();
        where.and(qo.userId.eq(userId));
        where.and(qoi.courseId.isNotNull());
        where.and(qo.status.eq(OrderStatus.PAID)); // ✅ 여기서 PAID 고정

        OrderSpecifier<?>[] orderSpecifiers = buildOrderSpecifiers(qo, qoi, pageable);

        List<OrderItem> content = queryFactory
                .selectFrom(qoi)
                .join(qoi.order, qo).fetchJoin()
                .join(qoi.course, qc).fetchJoin()
                .join(qc.user, qu).fetchJoin()
                .where(where)
                .orderBy(orderSpecifiers)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(qoi.count())
                .from(qoi)
                .join(qoi.order, qo)
                .where(where)
                .fetchOne();

        return new PageImpl<>(content, pageable, total == null ? 0 : total);
    }

    private OrderSpecifier<?>[] buildOrderSpecifiers(QOrder qo, QOrderItem qoi, Pageable pageable) {
        if (pageable.getSort().isEmpty()) {
            return new OrderSpecifier<?>[]{ qo.orderedAt.desc() };
        }

        return pageable.getSort().stream()
                .map(order -> {
                    com.querydsl.core.types.Order direction =
                            order.isAscending() ? com.querydsl.core.types.Order.ASC : com.querydsl.core.types.Order.DESC;

                    return switch (order.getProperty()) {
                        case "orderedAt" -> new OrderSpecifier<>(direction, qo.orderedAt);
                        case "orderPrice" -> new OrderSpecifier<>(direction, qoi.lineAmount);
                        default -> new OrderSpecifier<>(direction, qo.orderedAt);
                    };
                })
                .toArray(OrderSpecifier[]::new);
    }
}
