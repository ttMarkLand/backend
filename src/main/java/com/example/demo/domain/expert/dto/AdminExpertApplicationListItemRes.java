package com.example.demo.domain.expert.dto;

import com.example.demo.base.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

public record AdminExpertApplicationListItemRes(
        Long id,
        Status status,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt,

        String applicantEmail,
        String applicantPhoneNumber,

        List<String> teachingLanguages,
        List<String> teachingAreas
) {
}
