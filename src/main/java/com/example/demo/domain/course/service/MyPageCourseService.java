package com.example.demo.domain.course.service;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.course.dto.MyCourseQuery;
import com.example.demo.domain.course.dto.MyCourseRes;
import com.example.demo.domain.course.dto.MyCoursesListRes;
import com.example.demo.domain.course.repository.CourseQueryRepository;
import com.example.demo.domain.order.entity.OrderItem;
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

    public MyCoursesListRes getMyCourses(Long userId, MyCourseQuery query, Pageable pageable) {

        // 정렬 적용
        Pageable sortedPageable = applySort(pageable, query.sort());

        // 강의 조회
        Page<OrderItem> courses =
                courseQueryRepository.findMyPaidCourses(userId, sortedPageable);

        // DTO 변환
        List<MyCourseRes> rows = courses.getContent().stream()
                .map(this::toMyCourseRes)
                .toList();

        // 통계 계산
        long totalPaid = courses.getContent().stream()
                .filter(oi -> oi.getOrder().getStatus() == OrderStatus.PAID)
                .mapToLong(com.example.demo.domain.order.entity.OrderItem::getLineAmount)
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
     * OrderItem을 MyCourseRes로 변환
     */
    private MyCourseRes toMyCourseRes(com.example.demo.domain.order.entity.OrderItem item) {
        var course = item.getCourse();
        var order = item.getOrder();
        var instructor = course.getUser();

        String orderedAt = order.getOrderedAt() == null ? "-" : KR_FMT.format(order.getOrderedAt());

        // ✅ 여기서는 무조건 PAID일 거라 "완료" 고정도 가능.
        // 그래도 방어적으로 유지:
        String orderStatus = (order.getStatus() == OrderStatus.PAID) ? "완료" : "기타";

        return new MyCourseRes(
                course.getId(),
                course.getCourseName(),
                course.getDescription(),
                course.getPrice(),
                item.getLineAmount(),
                orderedAt,
                orderStatus,
                instructor != null ? instructor.getNickname() : "알 수 없음",
                0
        );
    }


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

}
