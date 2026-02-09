package com.example.demo.domain.user.repository;

import java.time.LocalDateTime;

public interface AdminUserSanctionListRow {
    Long getUserId();
    String getNickName();

    String getSanctionType();
    LocalDateTime getStartedAt();
    LocalDateTime getExpiredAt();
    LocalDateTime getReleasedAt();

    String getReason();
}
