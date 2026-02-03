package com.example.demo.domain.expert.service;

import com.example.demo.base.attachment.entity.UploadStagingFile;
import com.example.demo.base.attachment.repository.UploadStagingFileRepository;
import com.example.demo.base.enums.Status;
import com.example.demo.base.enums.StorageProvider;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.expert.dto.ExpertApplicationRes;
import com.example.demo.domain.expert.dto.ExpertApplyReq;
import com.example.demo.domain.expert.entity.ExpertApplication;
import com.example.demo.domain.expert.entity.ExpertApplicationDetail;
import com.example.demo.domain.expert.entity.ExpertApplicationsAtt;
import com.example.demo.domain.expert.mapping.ExpertApplicationDetailMapper;
import com.example.demo.domain.expert.mapping.ExpertApplicationMapper;
import com.example.demo.domain.expert.repository.ExpertApplicationDetailRepository;
import com.example.demo.domain.expert.repository.ExpertApplicationRepository;
import com.example.demo.domain.expert.repository.ExpertApplicationsAttRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpertApplicationService {

    private final ExpertApplicationRepository applicationRepository;
    private final ExpertApplicationDetailRepository applicationDetailRepository;
    private final ExpertApplicationsAttRepository attRepository;

    private final UploadStagingFileRepository uploadStagingFileRepository;

    private final ExpertApplicationMapper applicationMapper;
    private final ExpertApplicationDetailMapper detailMapper;

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucket;

    @Transactional
    public ExpertApplicationRes apply(Long userId, ExpertApplyReq req) {

        // 1) 중복 신청 차단 (PENDING)
        boolean exists = applicationRepository.existsByUserIdAndStatusIn(
                userId,
                List.of(Status.PENDING)
        );
        if (exists) {
            throw new BusinessException(ErrorCode.CONFLICT, "이미 심사 대기중인 전문가 신청이 존재합니다.");
        }

        // 2) 전문가 신청 내역 저장
        ExpertApplication app = new ExpertApplication();
        app.setUserId(userId);
        ExpertApplication savedApp = applicationRepository.save(app);

        // 3) 계좌번호 마스킹 (숫자만 저장 + 검증)
        String storedAccountNumber = (req.accountNumber() == null) ? "" : req.accountNumber().replaceAll("[^0-9]", "");
        if (storedAccountNumber.length() < 6 || storedAccountNumber.length() > 30) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "계좌번호 길이가 올바르지 않습니다.");
        }

        // 4) 전문가 신청 세부 내용 저장 (공유 PK)
        ExpertApplicationDetail detail = detailMapper.toEntity(req, storedAccountNumber);
        detail.setExpertApplicationId(savedApp.getId());
        ExpertApplicationDetail savedDetail = applicationDetailRepository.save(detail);

        // 5) 증빙파일 stagingId 검증 + expert_applications_att 생성
        List<Long> stagingIds = Optional.ofNullable(req.proofStagingIds()).orElseGet(List::of);
        if (stagingIds.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "증빙파일을 1개 이상 첨부해주세요.");
        }
        if (stagingIds.size() > 5) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "증빙파일은 최대 5개까지 첨부 가능합니다.");
        }

        // 중복 제거(같은 id 여러 번 방지)
        List<Long> uniqueIds = stagingIds.stream().distinct().collect(Collectors.toList());

        List<UploadStagingFile> rows = uploadStagingFileRepository.findAllById(uniqueIds);
        if (rows.size() != uniqueIds.size()) {
            Set<Long> found = rows.stream().map(UploadStagingFile::getId).collect(Collectors.toSet());
            List<Long> missing = uniqueIds.stream().filter(id -> !found.contains(id)).toList();
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "staging file not found: " + missing);
        }

        // staging/<userId>/<purposePrefix>/... 형태 강제
        // AttService에서 EXPERT_CERT_PROOF -> "expert-cert-proof"로 키를 만들도록 했다는 전제
        final String requiredPrefixSegment = "/expert-cert-proof/";

        List<ExpertApplicationsAtt> attEntities = new ArrayList<>();

        for (UploadStagingFile row : rows) {
            // (A) 소유자 검증
            if (!Objects.equals(row.getUploadById(), userId)) {
                throw new BusinessException(ErrorCode.FORBIDDEN, "다른 사용자의 staging 파일입니다. stagingId=" + row.getId());
            }

            // (B) 목적 검증(현재 UploadStagingFile에 purpose 컬럼이 없어서 s3Key로 판별)
            String key = row.getS3Key();
            if (key == null || !key.contains(requiredPrefixSegment)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "증빙 목적이 아닌 파일입니다. stagingId=" + row.getId());
            }

            // (C) 실제 업로드 존재 검증(HEAD)
            // - 프론트가 /api/attachment/status를 안 불러도 여기서 존재 확인 가능
            String checksum = row.getChecksum();
            try {
                var head = s3Client.headObject(
                        HeadObjectRequest.builder()
                                .bucket(bucket)
                                .key(key)
                                .build()
                );
                // eTag를 checksum으로 사용(없으면 빈 문자열)
                if (checksum == null || checksum.isBlank()) {
                    checksum = (head.eTag() == null) ? "" : head.eTag();
                }
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.CONFLICT, "업로드가 완료되지 않은 파일입니다. stagingId=" + row.getId());
            }

            // (D) expert_applications_att row 생성
            ExpertApplicationsAtt att = new ExpertApplicationsAtt();
            att.setExpertApplicationId(savedApp.getId());

            att.setStorageProvider(StorageProvider.S3);
            att.setS3Key(key);
            att.setContentType(row.getContentType());
            att.setFileSizeBytes(row.getFileSizeBytes());
            att.setOriginalFileName(row.getOriginalFileName());

            // BaseAttEntity의 checksum은 NOT NULL이라서 빈문자라도 넣어야 함
            att.setChecksum((checksum == null) ? "" : checksum);

            attEntities.add(att);
        }

        attRepository.saveAll(attEntities);

        // 6) 응답 (마스킹 포함)
        return applicationMapper.toResponse(savedApp, savedDetail);
    }
}
