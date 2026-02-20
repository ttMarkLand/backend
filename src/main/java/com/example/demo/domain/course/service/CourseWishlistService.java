package com.example.demo.domain.course.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.course.dto.wish.CourseWishlistToggleRes;
import com.example.demo.domain.course.entity.CourseWishlist;
import com.example.demo.domain.course.repository.CourseRepository;
import com.example.demo.domain.course.repository.CourseWishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CourseWishlistService {

    private final CourseWishlistRepository courseWishlistRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public CourseWishlistToggleRes toggle(Long userId, Long courseId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        if (!courseRepository.existsById(courseId)) {
            throw new BusinessException(ErrorCode.COURSE_NOT_FOUND);
        }

        // 이미 찜이면 삭제
        if (courseWishlistRepository.existsByUserIdAndCourseId(userId, courseId)) {
            courseWishlistRepository.deleteByUserIdAndCourseId(userId, courseId);
            return new CourseWishlistToggleRes(courseId, false);
        }

        // 없으면 생성
        try {
            courseWishlistRepository.save(
                    CourseWishlist.builder()
                            .userId(userId)
                            .courseId(courseId)
                            .build()
            );
            return new CourseWishlistToggleRes(courseId, true);
        } catch (DataIntegrityViolationException e) {
            // 동시 클릭/중복 insert 레이스 방어(uk_user_course가 막음) → 결과는 "찜됨"으로 정리
            return new CourseWishlistToggleRes(courseId, true);
        }
    }

    @Transactional(readOnly = true)
    public Set<Long> findWishedCourseIds(Long userId, List<Long> courseIds) {
        if (userId == null || courseIds == null || courseIds.isEmpty()) return Set.of();
        return new HashSet<>(courseWishlistRepository.findCourseIdsByUserIdAndCourseIdIn(userId, courseIds));
    }
}
