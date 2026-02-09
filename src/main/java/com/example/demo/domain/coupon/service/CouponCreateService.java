package com.example.demo.domain.coupon.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.coupon.dto.CouponCreateReq;
import com.example.demo.domain.coupon.entity.Coupon;
import com.example.demo.domain.coupon.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CouponCreateService {

    private final CouponRepository couponRepository;

    public void create(CouponCreateReq req, Long id) {

        validate(req);

        couponRepository.save(
                Coupon.builder()
                        .couponName(req.name())
                        .courseId(req.courseId())
                        .discount(req.discount())
                        .startDate(req.startDate())
                        .expirationDate(req.expireDate())
                        .createBy(id)
                        .build()
        );

    }


    private void validate(CouponCreateReq req) {
        // name: null + blank 방지
        if (req.name() == null || req.name().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }

        // discount: null 가능성 방어 + 범위 체크
        if ( req.discount() < 0 || req.discount() > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }

        if (req.startDate() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }
        if (req.expireDate() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }

        // 기간 순서 체크 (같은 날 허용 여부는 정책에 따라)
        if (req.expireDate().isBefore(req.startDate())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }
    }
}



