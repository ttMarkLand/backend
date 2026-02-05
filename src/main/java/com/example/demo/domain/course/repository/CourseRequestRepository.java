package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.CourseAtt;
import com.example.demo.domain.course.entity.CourseRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRequestRepository extends JpaRepository<CourseRequest, Long> {
}
