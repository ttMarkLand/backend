package com.example.demo.domain.course.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.course.dto.learning.LearningCoursePageRes;
import com.example.demo.domain.course.dto.learning.LearningMyCourseRes;
import com.example.demo.domain.course.dto.learning.LearningPlaybackRes;
import com.example.demo.domain.course.dto.learning.LearningProgressUpdateReq;
import com.example.demo.domain.course.service.LearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/learning")
public class CourseLearningController {

    private final LearningService learningService;

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<LearningCoursePageRes> getCoursePage(
            @PathVariable Long courseId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long id = user.getId();
        return ResponseEntity.ok(learningService.getCoursePage(courseId, id));
    }

    @PostMapping("/units/{coursesCurriculumId}/playback")
    public ResponseEntity<LearningPlaybackRes> playback(
            @PathVariable Long coursesCurriculumId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long id = user.getId();
        return ResponseEntity.ok(learningService.playback(coursesCurriculumId, id));
    }

    @PatchMapping("/units/{coursesCurriculumId}/progress")
    public ResponseEntity<Void> updateProgress(
            @PathVariable Long coursesCurriculumId,
            @Valid @RequestBody LearningProgressUpdateReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long id = user.getId();
        learningService.updateProgress(coursesCurriculumId, req, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my/courses")
    public ResponseEntity<List<LearningMyCourseRes>> myCourses(
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long id = user.getId();
        return ResponseEntity.ok(learningService.getMyCourses(id));
    }
}
