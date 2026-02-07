package com.example.demo.domain.coupon.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.coupon.dto.CouponListRes;
import com.example.demo.domain.coupon.dto.UserIdCourseIdDto;
import com.example.demo.domain.coupon.queryDSL.CouponCartQueryRepository;
import com.example.demo.domain.coupon.repository.CouponRepository;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.course.repository.CourseRepository;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CouponListService {

    private final UserRepository userRepository;
    private final CouponRepository couponRepository;
    private final CourseRepository courseRepository;
    private final CouponCartQueryRepository couponCartQueryRepository;

    @Transactional
    public List<CouponListRes> myCoupon(Long userId, Long courseId) {

        UserIdCourseIdDto userIdCourseIdDto = valid(userId, courseId);

        LocalDateTime now = LocalDateTime.now();

        return couponCartQueryRepository.findMyAvailableCoupons(userId, courseId, now);

    }


    public UserIdCourseIdDto valid(Long userId, Long courseId){
        User user = userRepository.findById(userId)
                .orElseThrow(()-> new BusinessException(ErrorCode.USER_NOT_FOUND));
        Optional<Course> course = courseRepository.findById(courseId);

        return UserIdCourseIdDto.builder()
                .userId(userId)
                .courseId(courseId)
                .build();
    }
}
