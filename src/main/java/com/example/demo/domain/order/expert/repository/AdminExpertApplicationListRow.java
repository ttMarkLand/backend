package com.example.demo.domain.order.expert.repository;

import com.example.demo.base.enums.Status;

import java.time.LocalDateTime;

public interface AdminExpertApplicationListRow {
    Long getId();

    Status getStatus();

    LocalDateTime getSubmittedAt();

    LocalDateTime getReviewedAt();

    String getApplicantName();

    String getApplicantPhoneNumber();
}
