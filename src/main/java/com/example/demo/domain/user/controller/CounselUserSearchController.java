package com.example.demo.domain.user.controller;

import com.example.demo.domain.user.dto.CounselUserSearchItemDto;
import com.example.demo.domain.user.service.CounselUserSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chatTalk/admin/users")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN_COUNSEL','ROLE_ADMIN_MASTER')")
public class CounselUserSearchController {
    private final CounselUserSearchService counselUserSearchService;

    @GetMapping("/search")
    public Page<CounselUserSearchItemDto> search(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String address,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return counselUserSearchService.search(email, address, page, size);
    }
}
