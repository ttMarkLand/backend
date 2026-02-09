package com.example.demo.domain.user.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.user.dto.AdminUserRestrictReq;
import com.example.demo.domain.user.dto.AdminUserSanctionExtendReq;
import com.example.demo.domain.user.dto.AdminUserSanctionListItemRes;
import com.example.demo.domain.user.dto.AdminUserSanctionRes;
import com.example.demo.domain.user.service.AdminUserRestrictionService;
import com.example.demo.domain.user.service.UserSanctionExpiryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/users")
public class AdminUserRestrictionController {

    private final AdminUserRestrictionService adminUserRestrictionService;

    // ✅ 자동 만료 배치 “즉시 실행” 검증용 (스케줄 기다리지 않기)
    private final UserSanctionExpiryService userSanctionExpiryService;

    @GetMapping("/restrictions")
    public Page<AdminUserSanctionListItemRes> getList(
            @RequestParam(defaultValue = "false") boolean activeOnly,
            Pageable pageable,
            @RequestHeader(value = "X-Debug", required = false) String debug, // optional, safe to remove
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails me
    ) {
        requireLogin(me);
        return adminUserRestrictionService.getAdminSanctionList(activeOnly, pageable);
    }

    @PostMapping("/{userId}/restrictions")
    public AdminUserSanctionRes restrict(
            @PathVariable Long userId,
            @RequestBody @Valid AdminUserRestrictReq req,
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails me
    ) {
        requireLogin(me);
        return adminUserRestrictionService.restrict(userId, req, me.getId());
    }

    @PostMapping("/{userId}/restrictions/extend")
    public AdminUserSanctionRes extend(
            @PathVariable Long userId,
            @RequestBody @Valid AdminUserSanctionExtendReq req,
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails me
    ) {
        requireLogin(me);
        return adminUserRestrictionService.extend(userId, req, me.getId());
    }

    @PostMapping("/{userId}/restrictions/release")
    public AdminUserSanctionRes release(
            @PathVariable Long userId,
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails me
    ) {
        requireLogin(me);
        return adminUserRestrictionService.release(userId, me.getId());
    }

    /**
     * ✅ 로컬에서만: 자동 만료 배치 1회 즉시 실행(테스트/검증용)
     *
     * - 만료 대상( releasedAt=null && expiredAt<=now )이 있으면 releasedAt이 채워짐
     * - 응답 updated가 0이면 만료 대상이 없거나(정상), 조건/데이터가 안 맞는 것
     */
    @Profile("local")
    @PostMapping("/restrictions/expire-now")
    public Map<String, Object> expireNow(
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails me
    ) {
        requireLogin(me);
        int updated = userSanctionExpiryService.expireOnceBatch();
        return Map.of("updated", updated);
    }

    private void requireLogin(CustomUserDetails me) {
        if (me == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
    }
}
