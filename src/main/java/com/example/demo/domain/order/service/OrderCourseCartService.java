package com.example.demo.domain.order.service;

import com.example.demo.base.attachment.service.AttachmentDownloadService;
import com.example.demo.base.enums.AttPurpose;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.course.dto.PresignDownloadReq;
import com.example.demo.domain.course.dto.PresignDownloadRes;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.course.entity.CourseAtt;
import com.example.demo.domain.course.repository.CourseAttRepository;
import com.example.demo.domain.course.repository.CourseRepository;
import com.example.demo.domain.entitlement.repository.UserEntitlementAccessRepository;
import com.example.demo.domain.order.dto.CourseCartAddReq;
import com.example.demo.domain.order.dto.CourseCartAddRes;
import com.example.demo.domain.order.dto.CourseCartItemRes;
import com.example.demo.domain.order.dto.CourseCartListRes;
import com.example.demo.domain.order.entity.CourseCartItem;
import com.example.demo.domain.order.repository.CourseCartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderCourseCartService {

    private final CourseCartItemRepository courseCartItemRepository;
    private final CourseRepository courseRepository;
    private final UserEntitlementAccessRepository userEntitlementAccessRepository;
    private final CourseAttRepository courseAttRepository;
    private final AttachmentDownloadService attachmentDownloadService;

    /**
     * 장바구니 담기
     * - 이미 구매한 강의면 차단
     * - 이미 장바구니에 담긴 강의면 차단
     * - qty는 항상 1
     */
    @Transactional
    public CourseCartAddRes addCourse(Long userId, CourseCartAddReq req) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        if (req == null || req.courseId() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "courseId required");
        }

        Long courseId = req.courseId();

        // 강의 존재 확인
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "course not found"));

        // 이미 구매한 강의면 장바구니 담기 금지
        if (userEntitlementAccessRepository.findByCourseIdAndUserId(courseId, userId).isPresent()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "already purchased");
        }

        // 이미 담김 체크(1차)
        if (courseCartItemRepository.existsByUserIdAndCourseId(userId, courseId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "already in cart");
        }

        // 저장(2차: 유니크로 동시요청 방어)
        try {
            CourseCartItem item = CourseCartItem.builder()
                    .userId(userId)
                    .courseId(course.getId())
                    .qty(1)
                    .build();
            courseCartItemRepository.save(item);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "already in cart");
        }

        int cartCount = (int) courseCartItemRepository.countByUserId(userId);

        return CourseCartAddRes.builder()
                .courseId(courseId)
                .cartCount(cartCount)
                .build();
    }

    /**
     * 장바구니 목록
     * - cartItem 기준으로 course를 한번에 조회해서 조립
     * - 코스 레벨 썸네일은 presignDownload 배치로 URL 포함해서 내려줌
     * - 쿠폰/할인 계산은 여기서 하지 않음 (prepare에서 처리)
     */
    @Transactional(readOnly = true)
    public CourseCartListRes getCart(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }

        List<CourseCartItem> cartItems = courseCartItemRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (cartItems.isEmpty()) {
            return CourseCartListRes.builder()
                    .items(List.of())
                    .courseIds(List.of())
                    .totalCount(0)
                    .totalAmount(0L)
                    .build();
        }

        // 장바구니에 담긴 courseId 목록(순서 보존)
        List<Long> courseIds = cartItems.stream()
                .map(CourseCartItem::getCourseId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        // course 한 번에 로드
        List<Course> courses = courseRepository.findAllById(courseIds);
        Map<Long, Course> courseMap = courses.stream()
                .collect(Collectors.toMap(Course::getId, Function.identity(), (a, b) -> a));

        // ===== 첨부(코스 레벨) 로드 + 썸네일 presign 배치 =====
        List<CourseAtt> atts = courseAttRepository.findByCourseIdIn(courseIds);

        Map<Long, List<CourseAtt>> attsByCourseId = atts.stream()
                .collect(Collectors.groupingBy(CourseAtt::getCourseId));

        List<Long> thumbnailAttIds = atts.stream()
                .filter(a -> a.getCoursesCurriculumId() == null)
                .filter(a -> a.getAttPurpose() == AttPurpose.COURSE_THUMBNAIL)
                .map(CourseAtt::getId)
                .distinct()
                .toList();

        Map<Long, PresignDownloadRes.Item> presignedThumbByAttId = new HashMap<>();
        if (!thumbnailAttIds.isEmpty()) {
            PresignDownloadRes presignRes =
                    attachmentDownloadService.presignDownload(new PresignDownloadReq(thumbnailAttIds));

            for (PresignDownloadRes.Item item : presignRes.items()) {
                presignedThumbByAttId.put(item.attId(), item);
            }
        }

        // ===== item 조립 =====
        List<CourseCartItemRes> items = new ArrayList<>();
        long totalAmount = 0L;

        for (CourseCartItem ci : cartItems) {
            Long courseId = ci.getCourseId();
            Course c = courseMap.get(courseId);

            int qty = 1; // 정책상 고정

            // 코스가 삭제됐거나 누락되면 UI/결제에서 별도 처리 필요.
            if (c == null) {
                items.add(CourseCartItemRes.builder()
                        .courseId(courseId)
                        .courseName("(삭제된 강의)")
                        .price(0L)
                        .languageCode(null)
                        .creatorName(null)
                        .thumbnailUrl(null)
                        .qty(qty)
                        .addedAt(ci.getCreatedAt())
                        .build());
                continue;
            }

            Long price = c.getPrice();
            if (price == null || price < 0) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid course price");
            }

            totalAmount += (price * qty);

            // 썸네일 URL
            List<CourseAtt> courseAtts = attsByCourseId.getOrDefault(c.getId(), List.of());
            CourseAtt thumbAtt = firstCourseLevelByPurpose(courseAtts, AttPurpose.COURSE_THUMBNAIL);

            String thumbnailUrl = null;
            if (thumbAtt != null) {
                PresignDownloadRes.Item p = presignedThumbByAttId.get(thumbAtt.getId());
                if (p != null) {
                    thumbnailUrl = p.url();
                }
            }

            // creatorName (N+1 방지 위해 안전한 fallback)
            String creatorName = null;
            try {
                if (c.getUser() != null && c.getUser().getNickname() != null) {
                    creatorName = String.valueOf(c.getUser().getNickname());
                } else if (c.getUserId() != null) {
                    creatorName = String.valueOf(c.getUserId());
                }
            } catch (Exception ignore) {
                if (c.getUserId() != null) creatorName = String.valueOf(c.getUserId());
            }

            items.add(CourseCartItemRes.builder()
                    .courseId(c.getId())
                    .courseName(c.getCourseName())
                    .price(price)
                    .languageCode(c.getLanguageCode())
                    .creatorName(creatorName)
                    .thumbnailUrl(thumbnailUrl)
                    .qty(qty)
                    .addedAt(ci.getCreatedAt())
                    .build());
        }

        return CourseCartListRes.builder()
                .items(items)
                .courseIds(courseIds)
                .totalCount(items.size())
                .totalAmount(totalAmount)
                .build();
    }

    /**
     * 장바구니에서 제거
     */
    @Transactional
    public void removeCourse(Long userId, Long courseId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        if (courseId == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "courseId required");
        }

        courseCartItemRepository.deleteByUserIdAndCourseId(userId, courseId);
    }

    /* 코스 레벨 첨부만 대상으로 목적별 첫 번째 */
    private CourseAtt firstCourseLevelByPurpose(List<CourseAtt> atts, AttPurpose purpose) {
        for (CourseAtt a : atts) {
            if (a.getCoursesCurriculumId() != null) continue;
            if (a.getAttPurpose() == purpose) return a;
        }
        return null;
    }
}
