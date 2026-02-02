package com.example.demo.domain.expert.mapping;

import com.example.demo.domain.expert.dto.ExpertApplicationResponse;
import com.example.demo.domain.expert.entity.ExpertApplication;
import org.springframework.stereotype.Component;

@Component
public class ExpertApplicationMapper {

    public ExpertApplicationResponse toResponse(ExpertApplication entity) {
        return ExpertApplicationResponse.builder()
                .id(entity.getId())
                .status(entity.getStatus())
                .submittedAt(entity.getSubmittedAt())
                .reviewedAt(entity.getReviewedAt())
                .build();
    }
}
