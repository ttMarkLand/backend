package com.example.demo.domain.order.expert.dto;

import com.example.demo.base.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

public record AdminExpertApplicationListItemRes(
        Long id,
        Status status,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt,

        String applicantName,
        String applicantPhoneNumber,

        List<String> teachingLanguages,
        List<String> teachingAreas
) {
}
