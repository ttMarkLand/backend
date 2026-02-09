package com.example.demo.domain.course.controller;

import com.example.demo.base.enums.LanguageCode;
import com.example.demo.base.enums.Status;
import com.example.demo.domain.course.dto.CourseListPageReq;
import com.example.demo.domain.course.dto.CourseListPageRes;
import com.example.demo.domain.course.dto.CourseListRes;
import com.example.demo.domain.course.service.CourseListService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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

    // ✅ 기존 유지
    @GetMapping("/list")
    public ResponseEntity<CourseListRes> courseList() {
        CourseListRes courseListRes = courseListService.list();
        return ResponseEntity.ok(courseListRes);
    }

    // ✅ 신규: 서버 페이징
    @GetMapping("/pageList")
    public ResponseEntity<CourseListPageRes> courseListPage(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,  // "PENDING" or "APPROVED,REJECTED"
            @RequestParam(required = false) String q,
            @RequestParam(required = false) LanguageCode languageCode,
            @RequestParam(required = false) String skills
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

        CourseListPageRes res = courseListService.pageList(req);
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
                // 잘못된 값은 무시 (enabled=true인데 set이 비면 spec에서 disjunction 처리)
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
