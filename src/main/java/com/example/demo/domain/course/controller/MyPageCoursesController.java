package com.example.demo.domain.course.controller;

import com.example.demo.domain.course.dto.MyCourseQuery;
import com.example.demo.domain.course.dto.MyCoursesListRes;
import com.example.demo.domain.course.service.MyPageCourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 마이페이지 "내 강의" 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/my-page")
public class MyPageCoursesController {

    private final MyPageCourseService myPageCourseService;

    /**
     * 사용자가 구매한 강의 목록 조회
     *
     * @param userId 사용자 ID
     * @param status 주문 상태 필터 (ALL, COMPLETED, REFUND, PENDING, FAILED)
     * @param sort   정렬 기준 (LATEST, OLDEST, PRICE_HIGH, PRICE_LOW)
     * @param page   페이지 번호 (1-base)
     * @param size   페이지 크기
     * @return 강의 목록 응답
     */
    @GetMapping("/courses")
    public ResponseEntity<MyCoursesListRes> getMyCourses(
            @RequestParam("userId") Long userId,
            @RequestParam(value = "status", required = false, defaultValue = "ALL") String status,
            @RequestParam(value = "sort", required = false, defaultValue = "LATEST") String sort,
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "size", required = false, defaultValue = "10") int size) {

        // 프론트의 1-base 페이지를 Spring Data JPA의 0-base로 변환
        var pageable = PageRequest.of(
                Math.max(0, page - 1),
                Math.min(Math.max(size, 1), 50));

        var query = new MyCourseQuery("COMPLETED", sort);
        var result = myPageCourseService.getMyCourses(userId, query, pageable);

        return ResponseEntity.ok(result);
    }
}
