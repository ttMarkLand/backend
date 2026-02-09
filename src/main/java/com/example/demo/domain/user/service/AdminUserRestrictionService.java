package com.example.demo.domain.user.service;

import com.example.demo.base.enums.ReasonCode;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.user.dto.AdminUserRestrictReq;
import com.example.demo.domain.user.dto.AdminUserSanctionExtendReq;
import com.example.demo.domain.user.dto.AdminUserSanctionListItemRes;
import com.example.demo.domain.user.dto.AdminUserSanctionRes;
import com.example.demo.domain.user.entity.UserSanctions;
import com.example.demo.domain.user.repository.AdminUserSanctionListRow;
import com.example.demo.domain.user.repository.UserSanctionsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Constructor;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminUserRestrictionService {

    private final UserSanctionsRepository userSanctionsRepository;

    @Transactional(readOnly = true)
    public Page<AdminUserSanctionListItemRes> getAdminSanctionList(boolean activeOnly, Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        return userSanctionsRepository.findAdminSanctionList(activeOnly, now, pageable)
                .map(this::toListItemRes);
    }

    @Transactional
    public AdminUserSanctionRes restrict(Long userId, AdminUserRestrictReq req, Long adminId) {
        if (req.sanctionType() == ReasonCode.NONE) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "sanctionType cannot be NONE for restrict");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiredAt = now.plusDays(req.durationDays());

        // ✅ 자동만료(배치) 주기 사이의 경계 상황을 피하려고 "진짜 활성"만 재사용
        // - releasedAt is null && expiredAt > now 인 것만 가져옴
        UserSanctions sanctions = userSanctionsRepository
                .findTopActiveByUserId(userId, now)
                .orElseGet(() -> {
                    UserSanctions created = newUserSanctionsInstance();
                    created.setUserId(userId);
                    return created;
                });

        sanctions.setAdminId(adminId);
        sanctions.setSanctionType(req.sanctionType().name());
        sanctions.setExpiredAt(expiredAt);
        sanctions.setReleasedAt(null);

        if (req.reason() != null && !req.reason().isBlank()) {
            sanctions.setReason(req.reason().trim());
        }

        UserSanctions saved = userSanctionsRepository.save(sanctions);

        return new AdminUserSanctionRes(
                toReasonCodeOrNone(saved.getSanctionType()),
                saved.getExpiredAt(),
                saved.getReleasedAt(),
                saved.getReason()
        );
    }

    @Transactional
    public AdminUserSanctionRes extend(Long userId, AdminUserSanctionExtendReq req, Long adminId) {
        LocalDateTime now = LocalDateTime.now();

        // ✅ 만료(expiredAt <= now)된 건은 "활성"이 아니므로 연장 불가
        UserSanctions sanctions = userSanctionsRepository
                .findTopActiveByUserId(userId, now)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "활성 제재가 없어 기간 연장을 할 수 없습니다."));

        LocalDateTime base = sanctions.getExpiredAt();
        if (base == null || !base.isAfter(now)) base = now;

        sanctions.setExpiredAt(base.plusDays(req.extendDays()));
        sanctions.setAdminId(adminId);

        if (req.reason() != null && !req.reason().isBlank()) {
            sanctions.setReason(req.reason().trim());
        }

        UserSanctions saved = userSanctionsRepository.save(sanctions);

        return new AdminUserSanctionRes(
                toReasonCodeOrNone(saved.getSanctionType()),
                saved.getExpiredAt(),
                saved.getReleasedAt(),
                saved.getReason()
        );
    }

    @Transactional
    public AdminUserSanctionRes release(Long userId, Long adminId) {
        LocalDateTime now = LocalDateTime.now();

        // ✅ 만료된 건(expiredAt <= now)은 자동만료 배치가 처리할 대상이므로
        // 수동 해제는 "진짜 활성"에만 적용
        UserSanctions sanctions = userSanctionsRepository
                .findTopActiveByUserId(userId, now)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "활성 제재가 존재하지 않아 해제할 수 없습니다."));

        sanctions.setReleasedAt(now);
        sanctions.setAdminId(adminId);

        UserSanctions saved = userSanctionsRepository.save(sanctions);

        return new AdminUserSanctionRes(
                ReasonCode.NONE,
                null,
                saved.getReleasedAt(),
                saved.getReason()
        );
    }

    private AdminUserSanctionListItemRes toListItemRes(AdminUserSanctionListRow row) {
        return new AdminUserSanctionListItemRes(
                row.getUserId(),
                row.getNickName(),
                toReasonCodeOrNone(row.getSanctionType()),
                row.getStartedAt(),
                row.getExpiredAt(),
                row.getReleasedAt(),
                row.getReason()
        );
    }

    private UserSanctions newUserSanctionsInstance() {
        try {
            Constructor<UserSanctions> c = UserSanctions.class.getDeclaredConstructor();
            c.setAccessible(true);
            return c.newInstance();
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "UserSanctions 인스턴스 생성 실패");
        }
    }

    private ReasonCode toReasonCodeOrNone(String raw) {
        if (raw == null || raw.isBlank()) return ReasonCode.NONE;
        try {
            return ReasonCode.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ReasonCode.NONE;
        }
    }
}
