package com.example.demo.base.attachment.service;

import com.example.demo.base.attachment.dto.UploadChangeStatusReq;
import com.example.demo.base.attachment.dto.UploadPresignReq;
import com.example.demo.base.attachment.dto.UploadPresignRes;
import com.example.demo.base.attachment.entity.UploadStagingFile;
import com.example.demo.base.attachment.repository.UploadStagingFileRepository;
import com.example.demo.base.enums.UploadStagingStatus;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttService {

    private final UploadStagingFileRepository uploadStagingFileRepository;
    private final S3Presigner s3Presigner;
    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucket;


    @Transactional
    public UploadPresignRes presign(UploadPresignReq req) {
        // ※ 필수값/형식 검증은 Controller의 @Valid에서 처리

        String contentType = (req.contentType() == null || req.contentType().isBlank())
                ? "application/octet-stream"
                : req.contentType().trim();

        String safeName = req.originalFileName().replaceAll("[\\\\/\\s]+", "_");
        String s3Key = "staging/" + req.uploadBy() + "/" + UUID.randomUUID() + "_" + safeName;

        UploadStagingFile saved = uploadStagingFileRepository.save(
                UploadStagingFile.builder()
                        .userId(req.uploadBy())
                        .storageProvider("S3")
                        .s3Key(s3Key)
                        .contentType(contentType)
                        .fileSizeBytes(req.fileSizeBytes())
                        .status(UploadStagingStatus.PRESIGNED)
                        .originalFileName(req.originalFileName())
                        .build()
        );

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(s3Key)
                .contentType(contentType) // 프론트 PUT의 Content-Type과 일치해야 함
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(10))
                .putObjectRequest(putObjectRequest)
                .build();

        String uploadUrl = s3Presigner.presignPutObject(presignRequest).url().toString();

        return new UploadPresignRes(saved.getId(), uploadUrl, s3Key);
    }

    @Transactional
    public void changeStatus(UploadChangeStatusReq req) {
        UploadStagingFile row = uploadStagingFileRepository.findById(req.stagingId())
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "staging file not found: " + req.stagingId()
                ));

        String result = req.result().trim().toUpperCase(Locale.ROOT); // COMPLETE / FAILED

        // 상태 전이 방어
        if (row.getStatus() == UploadStagingStatus.UPLOADED) {
            if ("COMPLETE".equals(result)) return; // 멱등 허용
            throw new BusinessException(ErrorCode.CONFLICT, "already uploaded stagingId=" + req.stagingId());
        }
        if (row.getStatus() == UploadStagingStatus.FAILED) {
            if ("FAILED".equals(result)) return; // 멱등 허용
            throw new BusinessException(ErrorCode.CONFLICT, "already failed stagingId=" + req.stagingId());
        }

        // 1) 프론트가 실패 통지 → 서버는 검증 없이 FAILED만 찍음
        if ("FAILED".equals(result)) {
            row.setStatus(UploadStagingStatus.FAILED);
            return;
        }

        // 2) 프론트가 성공 통지(complete) → 서버가 HEAD로 “실제 존재” 확인 후 UPLOADED 확정
        if ("COMPLETE".equals(result)) {
            try {
                s3Client.headObject(
                        HeadObjectRequest.builder()
                                .bucket(bucket)
                                .key(row.getS3Key())
                                .build()
                );
                row.setStatus(UploadStagingStatus.UPLOADED);
                return;
            } catch (Exception e) {
                row.setStatus(UploadStagingStatus.FAILED);
                // 여기서 어떤 에러코드로 던질지는 너 정책 선택
                throw new BusinessException(ErrorCode.CONFLICT, "upload verify failed for stagingId=" + req.stagingId());
            }
        }

        // Pattern 검증이 걸러주긴 하지만, 안전장치
        throw new BusinessException(ErrorCode.BAD_REQUEST, "result must be complete or failed");
    }
}
