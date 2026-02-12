package com.example.demo.domain.user.repository;

import com.example.demo.domain.user.dto.AdminUserReportListItemRes;
import com.example.demo.domain.user.dto.AdminUserReportSearchCond;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// 관리자 신고 목록 조회 전용
public interface UserReportAdminQueryRepository {
    Page<AdminUserReportListItemRes> search(AdminUserReportSearchCond cond, Pageable pageable);
}
