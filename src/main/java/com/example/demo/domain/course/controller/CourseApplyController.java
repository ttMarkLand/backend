package com.example.demo.domain.course.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.course.dto.CourseApplyReq;
import com.example.demo.domain.course.service.CourseApplyService;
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
}
