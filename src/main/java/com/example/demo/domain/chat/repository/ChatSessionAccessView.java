package com.example.demo.domain.chat.repository;

import java.time.LocalDateTime;

public interface ChatSessionAccessView {
    Long getId();
    Long getUserId();
    Long getCounselorId();
    LocalDateTime getStartedAt();
    String getStatus();
    LocalDateTime getEndedAt();
}
