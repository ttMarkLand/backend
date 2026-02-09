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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/users")
public class AdminUserRestrictionController {

    private final AdminUserRestrictionService adminUserRestrictionService;

    private final UserSanctionExpiryService userSanctionExpiryService;

    @GetMapping("/restrictions")
    public Page<AdminUserSanctionListItemRes> getList(
            @RequestParam(defaultValue = "false") boolean activeOnly,
            Pageable pageable,
            @RequestHeader(value = "X-Debug", required = false) String debug,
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

    private void requireLogin(CustomUserDetails me) {
        if (me == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
    }
}
