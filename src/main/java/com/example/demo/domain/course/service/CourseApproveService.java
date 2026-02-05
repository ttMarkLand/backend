package com.example.demo.domain.course.service;

import com.example.demo.base.enums.Status;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.course.dto.CourseApproveReq;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.course.entity.CourseRequest;
import com.example.demo.domain.course.repository.CourseRepository;
import com.example.demo.domain.course.repository.CourseRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseApproveService {

    private final CourseRepository courseRepository;
    private final CourseRequestRepository courseRequestRepository;

    @Transactional
    public void approve(CourseApproveReq req, Long id) {
        Long courseId = req.courseId();
        Course course = courseRepository.findById(courseId)
                .orElseThrow(()->new BusinessException(ErrorCode.COURSE_NOT_FOUND));

        if (course.getStatus() != Status.PENDING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST);
        }

        course.setStatus(Status.APPROVED);

        CourseRequest courseRequest = courseRequestRepository.findByCourse_Id(courseId)
                .orElseThrow(()->new BusinessException(ErrorCode.COURSE_REQUEST_NOT_FOUND));
        courseRequest.setStatus(Status.APPROVED);
        courseRequest.setProcessedBy_id(id);
    }
}
