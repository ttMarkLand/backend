package com.example.demo.domain.user.repository;

import com.example.demo.domain.user.entity.UserReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserReportRepository extends JpaRepository<UserReport, Long>, UserReportAdminQueryRepository {
}
