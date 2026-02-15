package com.example.demo.domain.course.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.course.dto.MyCourseQuery;
import com.example.demo.domain.course.dto.MyCourseRes;
import com.example.demo.domain.course.dto.MyCoursesListRes;
import com.example.demo.domain.course.repository.CourseQueryRepository;
import com.example.demo.domain.order.entity.CourseOrderItem;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 마이페이지 "내 강의" 비즈니스 로직
 */
@Service
@RequiredArgsConstructor
public class MyPageCourseService {

    private final CourseQueryRepository courseQueryRepository;

    private static final DateTimeFormatter KR_FMT = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");

    /**
     * 사용자가 구매한 강의 목록 조회
     *
     * @param userId   사용자 ID
     * @param query    필터 조건 (status, sort)
     * @param pageable 페이징 정보
     * @return 강의 목록 응답
     */
    public MyCoursesListRes getMyCourses(Long userId, MyCourseQuery query, Pageable pageable) {

        // 상태 필터 변환
        OrderStatusFilter filter = OrderStatusFilter.from(query.status());

        // 정렬 적용
        Pageable sortedPageable = applySort(pageable, query.sort());

        // 강의 조회
        Page<CourseOrderItem> courses = courseQueryRepository.findMyCourses(
                userId,
                filter.toOrderStatuses(),
                sortedPageable);

        // DTO 변환
        List<MyCourseRes> rows = courses.getContent().stream()
                .map(this::toMyCourseRes)
                .toList();

        // 통계 계산
        long totalPaid = courses.getContent().stream()
                .filter(coi -> coi.getOrder().getStatus() == OrderStatus.PAID)
                .mapToLong(CourseOrderItem::getOrderPrice)
                .sum();

        // 응답 조립
        var summary = new MyCoursesListRes.Summary(
                totalPaid,
                0L, // 환불 금액 (추후 확장)
                0, // 평균 진도율 (추후 확장)
                (int) courses.getTotalElements());

        var pageMeta = new MyCoursesListRes.PageMeta(
                courses.getNumber() + 1, // 1-base 페이지
                courses.getSize(),
                courses.getTotalElements(),
                courses.getTotalPages());

        return new MyCoursesListRes(summary, pageMeta, rows);
    }

    /**
     * CourseOrderItem을 MyCourseRes로 변환
     */
    private MyCourseRes toMyCourseRes(CourseOrderItem item) {
        var course = item.getCourse();
        var order = item.getOrder();
        var instructor = course.getUser();

        String orderedAt = order.getOrderedAt() == null
                ? "-"
                : KR_FMT.format(order.getOrderedAt());

        String orderStatus = toStatusLabel(order.getStatus());

        return new MyCourseRes(
                course.getId(),
                course.getCourseName(),
                course.getDescription(),
                course.getPrice(),
                item.getOrderPrice(),
                orderedAt,
                orderStatus,
                instructor != null ? instructor.getNickname() : "알 수 없음",
                0 // 진도율 (추후 확장)
        );
    }

    /**
     * OrderStatus를 한글 라벨로 변환
     */
    private String toStatusLabel(OrderStatus status) {
        return switch (status) {
            case PAID -> "완료";
            case REFUND -> "환불";
            case PENDING -> "대기";
            case FAILED, REJECTED -> "실패";
        };
    }

    /**
     * Sort 파라미터를 기반으로 Pageable 재생성
     *
     * @param pageable  기존 Pageable
     * @param sortParam "LATEST", "OLDEST", "PRICE_HIGH", "PRICE_LOW"
     * @return 정렬이 적용된 새로운 Pageable
     */
    private Pageable applySort(Pageable pageable, String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            // 기본값: 최신순
            return PageRequest.of(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "orderedAt"));
        }

        Sort sort = switch (sortParam.toUpperCase()) {
            case "LATEST" -> Sort.by(Sort.Direction.DESC, "orderedAt");
            case "OLDEST" -> Sort.by(Sort.Direction.ASC, "orderedAt");
            case "PRICE_HIGH" -> Sort.by(Sort.Direction.DESC, "orderPrice");
            case "PRICE_LOW" -> Sort.by(Sort.Direction.ASC, "orderPrice");
            default -> Sort.by(Sort.Direction.DESC, "orderedAt");
        };

        return PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort);
    }

    /**
     * 주문 상태 필터 Enum
     */
    private enum OrderStatusFilter {
        ALL,
        COMPLETED,
        PENDING,
        FAILED,
        REFUND;

        static OrderStatusFilter from(String raw) {
            if (raw == null)
                return ALL;
            return switch (raw.toUpperCase()) {
                case "COMPLETED", "PAID", "완료" -> COMPLETED;
                case "REFUND", "환불" -> REFUND;
                case "PENDING", "대기" -> PENDING;
                case "FAILED", "REJECTED", "실패" -> FAILED;
                case "ALL", "전체" -> ALL;
                default -> ALL;
            };
        }

        List<OrderStatus> toOrderStatuses() {
            return switch (this) {
                case COMPLETED -> List.of(OrderStatus.PAID);
                case REFUND -> List.of(OrderStatus.REFUND);
                case PENDING -> List.of(OrderStatus.PENDING);
                case FAILED -> List.of(OrderStatus.FAILED, OrderStatus.REJECTED);
                case ALL -> List.of(OrderStatus.PAID, OrderStatus.PENDING, OrderStatus.FAILED, OrderStatus.REJECTED);
            };
        }
    }
}
