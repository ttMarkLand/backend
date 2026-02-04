package com.example.demo.domain.course.controller;

import com.example.demo.domain.course.dto.CourseApprovalListRes;
import com.example.demo.domain.course.service.CourseListService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/course")
public class CourseListController {
    private final CourseListService courseListService;

    @GetMapping("/list")
    public ResponseEntity<CourseApprovalListRes> courseList(){

        CourseApprovalListRes courseApprovalListRes = courseListService.list();

        return ResponseEntity.ok().body(courseApprovalListRes);
    }
}
