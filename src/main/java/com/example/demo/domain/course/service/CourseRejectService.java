package com.example.demo.domain.course.service;

import com.example.demo.base.attachment.service.AttDeleteService;
import com.example.demo.base.enums.Status;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.course.dto.CourseRejectReq;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.course.entity.CourseAtt;
import com.example.demo.domain.course.entity.CourseRequest;
import com.example.demo.domain.course.repository.CourseAttRepository;
import com.example.demo.domain.course.repository.CourseRepository;
import com.example.demo.domain.course.repository.CourseRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CourseRejectService {

    private final CourseRepository courseRepository;
    private final CourseRequestRepository courseRequestRepository;
    private final CourseAttRepository courseAttRepository;
    private final AttDeleteService attDeleteService;



    @Transactional
    public void reject(CourseRejectReq req, Long id) {
        Long courseId = req.courseId();
        String reason = req.reasonCode();

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));

        if (course.getStatus() != Status.PENDING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST); // 없으면 새로 만들기
        }

        course.setStatus(Status.REJECTED);

        CourseRequest courseRequest = courseRequestRepository.findByCourse_Id(courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_REQUEST_NOT_FOUND));
        courseRequest.setStatus(Status.REJECTED);
        courseRequest.setReason(reason);
        courseRequest.setProcessedBy_id(id);

        List<CourseAtt> courseAttList = courseAttRepository.findAllByCourseId(courseId);

        // 1) S3 key를 미리 뽑아둠(커밋 후에도 필요)
        List<String> s3Keys = courseAttList.stream()
                .map(CourseAtt::getS3Key)
                .filter(k -> k != null && !k.isBlank())
                .toList();

        // 2) DB는 일괄 삭제 (루프 deleteById는 N번 쿼리)
        courseAttRepository.deleteAllInBatch(courseAttList);
        // 또는 레포에 있으면: courseAttRepository.deleteAllByCourseId(courseId);

        // 3) DB 커밋 성공 후 S3 삭제
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                for (String key : s3Keys) {
                    try {
                        attDeleteService.delete(key);
                    } catch (Exception e) {
                        log.error("S3 delete failed afterCommit. courseId={}, processedById={}, s3Key={}",
                                courseId, id, key, e);
                    }
                }
            }
        });
    }
}
