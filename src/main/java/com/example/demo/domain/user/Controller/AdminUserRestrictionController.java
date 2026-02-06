package com.example.demo.domain.user.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.user.dto.AdminUserRestrictReq;
import com.example.demo.domain.user.dto.AdminUserSanctionExtendReq;
import com.example.demo.domain.user.dto.AdminUserSanctionListItemRes;
import com.example.demo.domain.user.dto.AdminUserSanctionRes;
import com.example.demo.domain.user.service.AdminUserRestrictionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/users")
public class AdminUserRestrictionController {

    private final AdminUserRestrictionService adminUserRestrictionService;

    @GetMapping("/restrictions")
    public Page<AdminUserSanctionListItemRes> getList(
            @RequestParam(defaultValue =  "false") boolean activeOnly,
            Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails me
    ) {
        requireAnyRole(me, "ROLE_INSTRUCTOR", "ROLE_ADMIN_MASTER");
        return adminUserRestrictionService.getAdminSanctionList(activeOnly, pageable);
    }

    @PostMapping("/{userId}/restrictions")
    public AdminUserSanctionRes restrict(
            @PathVariable Long userId,
            @RequestBody @Valid AdminUserRestrictReq req,
            @AuthenticationPrincipal CustomUserDetails me
    ) {
        requireAnyRole(me, "ROLE_INSTRUCTOR", "ROLE_ADMIN_MASTER");
        return adminUserRestrictionService.restrict(userId, req, me.getId());
    }

    @PostMapping("/{userId}/restrictions/extend")
    public AdminUserSanctionRes extend(
            @PathVariable Long userId,
            @RequestBody @Valid AdminUserSanctionExtendReq  req,
            @AuthenticationPrincipal CustomUserDetails me
    ) {
        requireAnyRole(me, "ROLE_INSTRUCTOR", "ROLE_ADMIN_MASTER");
        return adminUserRestrictionService.extend(userId, req, me.getId());
    }

    @PostMapping("/{userId}/restrictions/release")
    public AdminUserSanctionRes release(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails me
    ) {
        requireAnyRole(me, "ROLE_INSTRUCTOR", "ROLE_ADMIN_MASTER");
        return adminUserRestrictionService.release(userId, me.getId());
    }

    private void requireAnyRole(CustomUserDetails me, String... alloedRoles) {
        if (me == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }

        for (GrantedAuthority ga : me.getAuthorities()) {
            String a = ga.getAuthority();
            for (String r : alloedRoles) {
                if (r.equals(a)) return;
            }
        }

        throw new BusinessException(ErrorCode.FORBIDDEN, "insufficient role");
    }
}
