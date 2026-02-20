package com.example.demo.domain.expert.service;

import com.example.demo.base.attachment.entity.UploadStagingFile;
import com.example.demo.base.attachment.repository.UploadStagingFileRepository;
import com.example.demo.base.attachment.service.AttService;
import com.example.demo.base.enums.Status;
import com.example.demo.base.enums.StorageProvider;
import com.example.demo.base.enums.UploadStagingStatus;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.expert.ExpertApplicationConstants;
import com.example.demo.domain.expert.dto.ExpertApplicationRes;
import com.example.demo.domain.expert.dto.ExpertApplyReq;
import com.example.demo.domain.expert.entity.ExpertApplication;
import com.example.demo.domain.expert.entity.ExpertApplicationDetail;
import com.example.demo.domain.expert.entity.ExpertAtt;
import com.example.demo.domain.expert.mapper.ExpertApplicationDetailMapper;
import com.example.demo.domain.expert.mapper.ExpertApplicationMapper;
import com.example.demo.domain.expert.repository.ExpertApplicationDetailRepository;
import com.example.demo.domain.expert.repository.ExpertApplicationRepository;
import com.example.demo.domain.expert.repository.ExpertAttRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpertApplicationService {

    private final ExpertApplicationRepository applicationRepository;
    private final ExpertApplicationDetailRepository applicationDetailRepository;
    private final ExpertAttRepository expertAttRepository;

    private final UploadStagingFileRepository uploadStagingFileRepository;

    private final ExpertApplicationMapper applicationMapper;
    private final ExpertApplicationDetailMapper detailMapper;

    private final ExpertApplicationTeachingMappingService teachingMappingService;
    private final AttService attService;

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

        // 2) 수업 가능 언어 허용 코드 검증 (KO, EN, JA, ZH)
        List<String> langCodes = Optional.ofNullable(req.teachingLanguages()).orElseGet(List::of).stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        for (String code : langCodes) {
            if (!ExpertApplicationConstants.ALLOWED_TEACHING_LANGUAGE_CODES.contains(code)) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                        "수업 가능 언어에 허용되지 않은 코드가 포함되어 있습니다. (허용: KO, EN, JA, ZH)");
            }
        }

        // 3) 전문가 신청 내역 저장
        ExpertApplication app = new ExpertApplication();
        app.setUserId(userId);
        ExpertApplication savedApp = applicationRepository.save(app);

        // 3) 계좌번호 마스킹 (숫자만 저장 + 검증)
        String storedAccountNumber = (req.accountNumber() == null)
                ? ""
                : req.accountNumber().replaceAll("[^0-9]", "");

        if (storedAccountNumber.length() < 6 || storedAccountNumber.length() > 30) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "계좌번호 길이가 올바르지 않습니다.");
        }

        // 4) 전문가 신청 세부 내용 저장 (공유 PK)
        ExpertApplicationDetail detail = detailMapper.toEntity(req, storedAccountNumber);
        detail.setExpertApplicationId(savedApp.getId());
        ExpertApplicationDetail savedDetail = applicationDetailRepository.save(detail);

        // 5) 증빙파일 stagingId 검증 + staging -> upload 승격 + expert_application_att 저장
        List<Long> stagingIds = Optional.ofNullable(req.proofStagingIds()).orElseGet(List::of);

        if (stagingIds.size() < ExpertApplicationConstants.MIN_PROOF_ATTACHMENTS) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "증빙파일을 1개 이상 첨부해주세요.");
        }
        if (stagingIds.size() > ExpertApplicationConstants.MAX_PROOF_ATTACHMENTS) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "증빙파일은 최대 5개까지 첨부 가능합니다.");
        }

        // 중복 제거
        List<Long> uniqueIds = stagingIds.stream().distinct().collect(Collectors.toList());
        if (uniqueIds.size() > ExpertApplicationConstants.MAX_PROOF_ATTACHMENTS) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "증빙파일은 최대 5개까지 첨부 가능합니다.");
        }

        // staging row 조회
        List<UploadStagingFile> rows = uploadStagingFileRepository.findAllById(uniqueIds);
        if (rows.size() != uniqueIds.size()) {
            Set<Long> found = rows.stream().map(UploadStagingFile::getId).collect(Collectors.toSet());
            List<Long> missing = uniqueIds.stream().filter(id -> !found.contains(id)).toList();
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "staging file not found: " + missing);
        }

        List<ExpertAtt> attEntities = new ArrayList<>();

        for (UploadStagingFile row : rows) {

            // (A) 소유자 검증
            // ⚠️ 프로젝트 필드명에 맞춰 필요시 교체: getUserId(), getUploadBy(), getUploadById() 등
            if (!Objects.equals(row.getUploadById(), userId)) {
                throw new BusinessException(ErrorCode.FORBIDDEN,
                        "다른 사용자의 staging 파일입니다. stagingId=" + row.getId());
            }

            // (B) 상태 검증: 반드시 UPLOADED
            if (row.getStatus() != UploadStagingStatus.UPLOADED) {
                throw new BusinessException(ErrorCode.CONFLICT,
                        "업로드가 완료(UPLOADED)되지 않은 파일입니다. stagingId=" + row.getId() + ", status=" + row.getStatus());
            }

            // (C) checksum 검증
            String checksum = row.getChecksum();
            if (checksum == null || checksum.isBlank()) {
                throw new BusinessException(ErrorCode.CONFLICT,
                        "checksum(ETag) 확인이 되지 않았습니다. /api/attachment/status(COMPLETE) 호출 여부를 확인하세요. stagingId=" + row.getId());
            }

            // (D) (선택) stagingKey 형식 검증
            // - presign에서 이미 목적별 prefix를 강제하고 있다면 최소한의 방어만 해도 됨
            String stagingKey = row.getS3Key();
            if (stagingKey == null || !stagingKey.startsWith("staging/" + userId + "/")) {
                throw new BusinessException(ErrorCode.BAD_REQUEST,
                        "stagingKey 형식이 올바르지 않습니다. stagingId=" + row.getId());
            }

            // (E) staging -> upload 승격
            String uploadKey = attService.moveStagingToUpload(stagingKey);

            // (F) 최종 att 저장 (✅ 반드시 uploadKey 저장)
            ExpertAtt att = ExpertAtt.builder()
                    .expertApplicationId(savedApp.getId())
                    .storageProvider(row.getStorageProvider() == null ? StorageProvider.S3 : row.getStorageProvider())
                    .originalFileName(row.getOriginalFileName())
                    .s3Key(uploadKey)
                    .contentType(row.getContentType())
                    .fileSizeBytes(row.getFileSizeBytes())
                    .checksum(checksum)
                    .build();


            attEntities.add(att);
        }

        // 일괄 저장
        expertAttRepository.saveAll(attEntities);

        // staging row 정리(삭제)
        // - 제출 성공 시점에 staging row를 DB에서 정리
        uploadStagingFileRepository.deleteAll(rows);

        teachingMappingService.insertMappings(
                savedApp.getId(),          // 실제 변수명에 맞춰 바꿔
                req.teachingLanguages(),      // 실제 DTO 메서드명에 맞춰 바꿔
                req.teachingAreas()
        );

        // 6) 응답 (마스킹 포함)
        return applicationMapper.toResponse(savedApp, savedDetail);
    }
}
