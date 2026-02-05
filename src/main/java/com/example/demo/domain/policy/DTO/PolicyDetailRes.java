package com.example.demo.domain.policy.DTO;

import com.example.demo.domain.policy.entity.Policy;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record PolicyDetailRes(
        Long policyId,
        String type,
        String version,
        String content,
        LocalDateTime effective_at,
        String status,
        String locale,
        boolean required
) {


}
