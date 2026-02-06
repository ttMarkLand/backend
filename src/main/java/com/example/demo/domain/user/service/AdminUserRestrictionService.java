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
        return userSanctionsRepository.findAdminSanctionList(activeOnly, pageable)
                .map(this::toListItemRes);
    }

    @Transactional
    public AdminUserSanctionRes restrict(Long userId, AdminUserRestrictReq req, Long adminId) {
        if (req.sanctionType() == ReasonCode.NONE) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "sanctionType cannot be NONE for restrict");
        }

        UserSanctions sanctions = userSanctionsRepository
                .findTopByUserIdAndReleasedAtIsNullOrderByExpiredAtDesc(userId)
                .orElseGet(() -> {
                    UserSanctions created = newUserSanctionsInstance();
                    created.setUserId(userId);
                    return created;
                });

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiredAt = now.plusDays(req.durationDays());

        sanctions.setAdminId(adminId);
        sanctions.setSanctionType(req.sanctionType().name());
        sanctions.setExpiredAt(expiredAt);
        sanctions.setReleasedAt(null);

        if(req.reason() != null && !req.reason().isBlank()) {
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
        UserSanctions sanctions = userSanctionsRepository
                .findTopByUserIdAndReleasedAtIsNullOrderByExpiredAtDesc(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "활성 제재가 없어 기간 연장을 할 수 없습니다."));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime base = sanctions.getExpiredAt();
        if (base == null || base.isBefore(now)) base = now;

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
        UserSanctions sanctions = userSanctionsRepository
                .findTopByUserIdAndReleasedAtIsNullOrderByExpiredAtDesc(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "활성 제재가 존재하지 않아 해제할 수 없습니다."));

        LocalDateTime now = LocalDateTime.now();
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
