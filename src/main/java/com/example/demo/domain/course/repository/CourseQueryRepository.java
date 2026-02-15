package com.example.demo.domain.course.repository;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.course.entity.QCourse;
import com.example.demo.domain.order.entity.QCourseOrderItem;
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
 * CourseOrderItem 기준으로 사용자의 구매 강의 목록을 조회하는 QueryDSL Repository
 */
@Repository
@RequiredArgsConstructor
public class CourseQueryRepository {

    private final JPAQueryFactory queryFactory;

    /**
     * 사용자가 구매한 강의 목록 조회 (CourseOrderItem 기준)
     *
     * @param userId   사용자 ID
     * @param statuses 주문 상태 필터 (null이면 전체)
     * @param pageable 페이징 정보
     * @return CourseOrderItem 페이지
     */
    public Page<com.example.demo.domain.order.entity.CourseOrderItem> findMyCourses(
            Long userId,
            List<OrderStatus> statuses,
            Pageable pageable) {

        QCourseOrderItem qcoi = QCourseOrderItem.courseOrderItem;
        QOrder qo = QOrder.order;
        QCourse qc = QCourse.course;
        QUser qu = QUser.user;

        BooleanBuilder where = new BooleanBuilder();
        where.and(qo.userId.eq(userId));

        // 상태 필터링
        if (statuses != null && !statuses.isEmpty()) {
            where.and(qo.status.in(statuses));
        }

        // 동적 정렬 처리
        OrderSpecifier<?>[] orderSpecifiers = buildOrderSpecifiers(qo, qcoi, pageable);

        // 데이터 조회 (N+1 방지를 위한 fetch join)
        List<com.example.demo.domain.order.entity.CourseOrderItem> content = queryFactory
                .selectFrom(qcoi)
                .join(qcoi.order, qo).fetchJoin()
                .join(qcoi.course, qc).fetchJoin()
                .join(qc.user, qu).fetchJoin() // 강사 정보
                .where(where)
                .orderBy(orderSpecifiers)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // 전체 개수 조회
        Long total = queryFactory
                .select(qcoi.count())
                .from(qcoi)
                .join(qcoi.order, qo)
                .where(where)
                .fetchOne();

        return new PageImpl<>(content, pageable, total == null ? 0 : total);
    }

    /**
     * Pageable의 Sort 정보를 기반으로 OrderSpecifier 배열 생성
     *
     * @param qo       QOrder 엔티티
     * @param qcoi     QCourseOrderItem 엔티티
     * @param pageable Pageable 객체
     * @return OrderSpecifier 배열
     */
    private OrderSpecifier<?>[] buildOrderSpecifiers(
            QOrder qo,
            QCourseOrderItem qcoi,
            Pageable pageable) {

        if (pageable.getSort().isEmpty()) {
            // 기본값: 구매일 최신순
            return new OrderSpecifier<?>[] { qo.orderedAt.desc() };
        }

        return pageable.getSort().stream()
                .map(order -> {
                    com.querydsl.core.types.Order direction = order.isAscending()
                            ? com.querydsl.core.types.Order.ASC
                            : com.querydsl.core.types.Order.DESC;

                    return switch (order.getProperty()) {
                        case "orderedAt" -> new OrderSpecifier<>(direction, qo.orderedAt);
                        case "orderPrice" -> new OrderSpecifier<>(direction, qcoi.orderPrice);
                        default -> new OrderSpecifier<>(direction, qo.orderedAt);
                    };
                })
                .toArray(OrderSpecifier[]::new);
    }
}
