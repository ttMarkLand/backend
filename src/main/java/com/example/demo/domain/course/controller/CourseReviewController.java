package com.example.demo.domain.course.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.course.dto.review.*;
import com.example.demo.domain.course.service.CourseReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/course")
public class CourseReviewController {

    private final CourseReviewService courseReviewService;

    @GetMapping("/{courseId}/reviews")
    public ResponseEntity<CourseReviewListRes> list(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Long cursor,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long viewerId = (user != null) ? user.getId() : null;
        return ResponseEntity.ok(courseReviewService.list(courseId, viewerId, limit, cursor));
    }

    @PostMapping("/{courseId}/reviews")
    public ResponseEntity<CourseReviewCreateRes> create(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseReviewCreateReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        return ResponseEntity.ok(courseReviewService.create(courseId, user.getId(), req));
    }

    @PutMapping("/{courseId}/reviews/{reviewId}")
    public ResponseEntity<CourseReviewUpdateRes> update(
            @PathVariable Long courseId,
            @PathVariable Long reviewId,
            @Valid @RequestBody CourseReviewUpdateReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        return ResponseEntity.ok(courseReviewService.update(courseId, reviewId, user.getId(), req));
    }

    @DeleteMapping("/{courseId}/reviews/{reviewId}")
    public ResponseEntity<CourseReviewDeleteRes> delete(
            @PathVariable Long courseId,
            @PathVariable Long reviewId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        return ResponseEntity.ok(courseReviewService.delete(courseId, reviewId, user.getId()));
    }
}
