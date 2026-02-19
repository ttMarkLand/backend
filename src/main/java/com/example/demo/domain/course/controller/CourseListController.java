package com.example.demo.domain.course.controller;

import com.example.demo.base.enums.LanguageCode;
import com.example.demo.base.enums.Status;
import com.example.demo.domain.course.dto.CourseListPageReq;
import com.example.demo.domain.course.dto.CourseListPageRes;
import com.example.demo.domain.course.dto.CourseListRes;
import com.example.demo.domain.course.dto.wish.CourseWishlistToggleRes;
import com.example.demo.domain.course.service.CourseListService;
import com.example.demo.domain.course.service.CourseWishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/course")
public class CourseListController {

    private final CourseListService courseListService;
    private final CourseWishlistService courseWishlistService;

    // (선택) list에서도 isWished 내려주고 싶으면 userId를 받아서 list(userId) 호출
    // 지금은 기존 유지로 둠
    @GetMapping("/list")
    public ResponseEntity<CourseListRes> courseList() {
        CourseListRes courseListRes = courseListService.list();
        return ResponseEntity.ok(courseListRes);
    }

    // 서버 페이징 (여기서 userId 받아서 service에 넘겨야 isWished 계산 가능)
    @GetMapping("/pageList")
    public ResponseEntity<CourseListPageRes> courseListPage(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,  // "PENDING" or "APPROVED,REJECTED"
            @RequestParam(required = false) String q,
            @RequestParam(required = false) LanguageCode languageCode,
            @RequestParam(required = false) String skills,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        boolean statusFilterEnabled = status != null && !status.isBlank();
        Set<Status> statuses = parseStatuses(status);
        Set<String> skillSet = parseSkills(skills);

        CourseListPageReq req = new CourseListPageReq(
                Math.max(pageNumber, 0),
                clampPageSize(pageSize),
                statusFilterEnabled,
                statuses,
                q,
                languageCode,
                skillSet
        );

        CourseListPageRes res = courseListService.pageList(req, userId);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{courseId}/wishlist/toggle")
    public CourseWishlistToggleRes toggle(
            @PathVariable Long courseId,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        return courseWishlistService.toggle(userId, courseId);
    }


    @GetMapping("/wishlist/list")
    public ResponseEntity<CourseListRes> myWishlist(
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        CourseListRes res = courseListService.wishlistList(userId);
        return ResponseEntity.ok(res);
    }

    private static int clampPageSize(int pageSize) {
        if (pageSize <= 0) return 10;
        return Math.min(pageSize, 50); // 폭주 방지
    }

    private static Set<Status> parseStatuses(String raw) {
        if (raw == null || raw.isBlank()) return EnumSet.noneOf(Status.class);

        EnumSet<Status> set = EnumSet.noneOf(Status.class);
        String[] parts = raw.split(",");
        for (String p : parts) {
            String token = p.trim();
            if (token.isEmpty()) continue;
            try {
                set.add(Status.valueOf(token));
            } catch (Exception ignore) {
            }
        }
        return set;
    }

    private static Set<String> parseSkills(String raw) {
        if (raw == null || raw.isBlank()) return Set.of();

        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
