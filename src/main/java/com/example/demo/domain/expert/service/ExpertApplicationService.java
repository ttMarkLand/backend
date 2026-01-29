package com.example.demo.domain.expert.service;

import com.example.demo.base.enums.Status;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.expert.dto.ExpertApplyRequest;
import com.example.demo.domain.expert.entity.ExpertApplication;
import com.example.demo.domain.expert.entity.ExpertApplicationDetail;
import com.example.demo.domain.expert.mapping.ExpertApplicationDetailMapper;
import com.example.demo.domain.expert.repository.ExpertApplicationRepository;
import com.example.demo.domain.expert.repository.ExpertApplicationDetailRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpertApplicationService {

    private final ExpertApplicationRepository applicationRepository;
    private final ExpertApplicationDetailRepository applicationDetailRepository;
    private final ExpertApplicationDetailMapper detailMapper;

    /*
    - 전문가 신청 (expert_applications db 저장 + expert_application_detail db 저장)

    - 흐름
        1. 중복 신청 (PENDING 상태) 차단
        2. expert_applications 저장 (신청자/상태/제출시간)
        3. expert_application_detail 저장 (폼 내용)
    */

    @Transactional
    public Long apply(Long userId, ExpertApplyRequest req) {

        // 1. 중복 신청 차단
        boolean exists = applicationRepository.existsByUserIdAndStatusIn(
                userId,
                List.of(Status.PENDING)
        );
        if (exists) {
            throw new BusinessException(ErrorCode.EXPERT_APPLICATION_ALREADY_PENDING);
        }

        // 2. expert_applications db 저장
        ExpertApplication app = new ExpertApplication();
        app.setUserId(userId);

        ExpertApplication saved = applicationRepository.save(app);

        // 3. 계좌번호 임시로 원문 저장, 응답 시 무조건 마스킹
        String storedAccountNumber = req.getAccountNumber().trim();

        // 4. expert_application_detail 저장 (폼 내용)
        ExpertApplicationDetail detail = detailMapper.toEntity(req, storedAccountNumber);
        detail.setExpertApplicationId(saved.getId()); // 공유 PK
        applicationDetailRepository.save(detail);

        return saved.getId();
    }
}
