package com.example.demo.domain.course.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.course.dto.CourseApplyReq;
import com.example.demo.domain.course.dto.CourseApproveReq;
import com.example.demo.domain.course.dto.CourseRejectReq;
import com.example.demo.domain.course.service.CourseApplyService;
import com.example.demo.domain.course.service.CourseApproveService;
import com.example.demo.domain.course.service.CourseRejectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/course")
public class CourseApplyController {

    private final CourseApplyService courseApplyService;
    private final CourseApproveService courseApproveService;
    private final CourseRejectService courseRejectService;

    @PostMapping("/apply")
    public ResponseEntity<Void> apply(
            @Valid @RequestBody CourseApplyReq req,
            @AuthenticationPrincipal CustomUserDetails user
            ) {
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long id = user.getId();
        courseApplyService.apply(req, id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/approve")
    public ResponseEntity<Void> approve(
            @RequestBody CourseApproveReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long id = user.getId();
        courseApproveService.approve(req, id);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/reject")
    public ResponseEntity<Void> reject(
            @RequestBody CourseRejectReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long id = user.getId();
        courseRejectService.reject(req, id);
        return ResponseEntity.ok().build();
    }
}
