package com.example.demo.domain.course.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.course.dto.review.*;
import com.example.demo.domain.course.entity.CourseReview;
import com.example.demo.domain.course.repository.CourseRepository;
import com.example.demo.domain.course.repository.CourseReviewRepository;
import com.example.demo.domain.entitlement.repository.UserEntitlementAccessRepository;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseReviewService {

    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 50;

    private static final int MIN_CONTENT_LEN = 10;
    private static final int MAX_CONTENT_LEN = 200;

    private final CourseReviewRepository courseReviewRepo;
    private final CourseRepository courseRepo;
    private final UserRepository userRepo;

    private final UserEntitlementAccessRepository entitlementAccessRepo;

    @Transactional(readOnly = true)
    public CourseReviewListRes list(Long courseId, Long viewerId, Integer limit, Long cursor) {
        int size = normalizeLimit(limit);

        if (!courseRepo.existsById(courseId)) {
            throw new BusinessException(ErrorCode.COURSE_NOT_FOUND, "course not found");
        }

        CourseReviewRepository.Aggregate agg = courseReviewRepo.aggregateByCourseId(courseId);
        double avg = agg.getAverageRating() == null ? 0.0 : agg.getAverageRating();
        long cnt = agg.getReviewCount() == null ? 0L : agg.getReviewCount();

        List<CourseReview> rows;
        if (cursor == null) {
            rows = courseReviewRepo.findFirstPage(courseId, PageRequest.of(0, size + 1));
        } else {
            rows = courseReviewRepo.findNextPage(courseId, cursor, PageRequest.of(0, size + 1));
        }

        boolean hasNext = rows.size() > size;
        if (hasNext) rows = rows.subList(0, size);

        Long nextCursor = null;
        if (hasNext && !rows.isEmpty()) {
            nextCursor = rows.get(rows.size() - 1).getId();
        }

        List<CourseReviewItemRes> items = new ArrayList<>(rows.size());
        for (CourseReview r : rows) {
            String nickname = (r.getUser() != null) ? r.getUser().getNickname() : null;
            boolean mine = viewerId != null && viewerId.equals(r.getUserId());

            items.add(new CourseReviewItemRes(
                    r.getId(),
                    r.getUserId(),
                    nickname,
                    r.getStar() == null ? 0 : r.getStar().intValue(),
                    r.getContent(),
                    r.getCreatedAt(),
                    mine
            ));
        }

        return new CourseReviewListRes(
                new CourseReviewSummaryRes(round1(avg), cnt),
                items,
                nextCursor
        );
    }

    @Transactional
    public CourseReviewCreateRes create(Long courseId, Long userId, CourseReviewCreateReq req) {
        if (!courseRepo.existsById(courseId)) {
            throw new BusinessException(ErrorCode.COURSE_NOT_FOUND, "course not found");
        }

        // ✅ 수강권한(구매) 체크: user_entitlement_access 기반
        assertEntitled(userId, courseId);

        Integer rating = req.rating();
        if (rating == null || rating < 1 || rating > 5) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "rating must be 1~5");
        }

        String content = req.content() == null ? "" : req.content().trim();
        validateContent(content);

        if (courseReviewRepo.existsByCourseIdAndUserId(courseId, userId)) {
            throw new BusinessException(ErrorCode.CONFLICT, "already reviewed");
        }

        CourseReview r = new CourseReview();
        r.setCourseId(courseId);
        r.setUserId(userId);
        r.setStar(rating.byteValue());
        r.setContent(content);

        try {
            courseReviewRepo.save(r);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.CONFLICT, "already reviewed");
        }

        User u = userRepo.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND, "user not found"));

        CourseReviewSummaryRes summary = loadSummary(courseId);

        CourseReviewItemRes created = new CourseReviewItemRes(
                r.getId(),
                userId,
                u.getNickname(),
                rating,
                r.getContent(),
                r.getCreatedAt(),
                true
        );

        return new CourseReviewCreateRes(created, summary);
    }

    @Transactional
    public CourseReviewUpdateRes update(Long courseId, Long reviewId, Long userId, CourseReviewUpdateReq req) {
        if (!courseRepo.existsById(courseId)) {
            throw new BusinessException(ErrorCode.COURSE_NOT_FOUND, "course not found");
        }

        // ✅ 수강권한(구매) 체크
        assertEntitled(userId, courseId);

        CourseReview r = courseReviewRepo.findByIdAndCourseId(reviewId, courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND, "review not found"));

        // ✅ 내 리뷰만 수정 가능
        if (!userId.equals(r.getUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "not owner");
        }

        Integer rating = req.rating();
        if (rating == null || rating < 1 || rating > 5) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "rating must be 1~5");
        }

        String content = req.content() == null ? "" : req.content().trim();
        validateContent(content);

        r.setStar(rating.byteValue());
        r.setContent(content);
        // JPA dirty checking으로 update

        User u = userRepo.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "user not found"));

        CourseReviewSummaryRes summary = loadSummary(courseId);

        CourseReviewItemRes updated = new CourseReviewItemRes(
                r.getId(),
                userId,
                u.getNickname(),
                rating,
                r.getContent(),
                r.getCreatedAt(),
                true
        );

        return new CourseReviewUpdateRes(updated, summary);
    }

    @Transactional
    public CourseReviewDeleteRes delete(Long courseId, Long reviewId, Long userId) {
        if (!courseRepo.existsById(courseId)) {
            throw new BusinessException(ErrorCode.COURSE_NOT_FOUND, "course not found");
        }

        // ✅ 수강권한(구매) 체크 (환불 등으로 권한 회수 시 삭제도 막고 싶다면 유지)
        assertEntitled(userId, courseId);

        CourseReview r = courseReviewRepo.findByIdAndCourseId(reviewId, courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND, "review not found"));

        // ✅ 내 리뷰만 삭제 가능
        if (!userId.equals(r.getUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "not owner");
        }

        courseReviewRepo.delete(r);

        CourseReviewSummaryRes summary = loadSummary(courseId);

        return new CourseReviewDeleteRes(reviewId, summary);
    }

    private void assertEntitled(Long userId, Long courseId) {
        if (!entitlementAccessRepo.existsByCourseIdAndUserId(courseId, userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "no entitlement");
        }
    }

    private void validateContent(String content) {
        if (content.length() < MIN_CONTENT_LEN) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "content too short");
        }
        if (content.length() > MAX_CONTENT_LEN) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "content too long");
        }
    }

    private CourseReviewSummaryRes loadSummary(Long courseId) {
        CourseReviewRepository.Aggregate agg = courseReviewRepo.aggregateByCourseId(courseId);
        double avg = agg.getAverageRating() == null ? 0.0 : agg.getAverageRating();
        long cnt = agg.getReviewCount() == null ? 0L : agg.getReviewCount();
        return new CourseReviewSummaryRes(round1(avg), cnt);
    }

    private int normalizeLimit(Integer limit) {
        int v = (limit == null) ? DEFAULT_LIMIT : limit;
        if (v < 1) v = DEFAULT_LIMIT;
        if (v > MAX_LIMIT) v = MAX_LIMIT;
        return v;
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
