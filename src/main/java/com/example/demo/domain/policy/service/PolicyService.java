package com.example.demo.domain.policy.service;


import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.policy.DTO.PolicyDetailRes;
import com.example.demo.domain.policy.entity.Policy;
import com.example.demo.domain.policy.repository.PolicyRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PolicyService {
    private final PolicyRepository policyRepository;

    public PolicyDetailRes Policies(Long id) {
        Policy policies = policyRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.VALIDATION_ERROR));
        return PolicyDetailRes.builder()
                .policyId(policies.getId())
                .type(policies.getType())
                .version(policies.getVersion())
                .content(policies.getContent())
                .effective_at(policies.getEffectiveAt())
                .status(policies.getStatus())
                .locale(policies.getLocale())
                .build();


    }

    public List<PolicyDetailRes> Actived() {
        var now = LocalDateTime.now();
        List<Policy> policiesList = policyRepository.findActiveLatestByLocale("ko-KR", now);


        return policiesList.stream()
                .map(p -> PolicyDetailRes.builder()
                        .policyId(p.getId())
                        .type(p.getType())
                        .version(p.getVersion())
                        .required(p.getRequired())
                        .build()

                ).toList();

    }


}
