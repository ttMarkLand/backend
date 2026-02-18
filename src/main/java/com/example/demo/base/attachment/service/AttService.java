package com.example.demo.base.attachment.service;

import com.example.demo.base.attachment.dto.UploadChangeStatusReq;
import com.example.demo.base.attachment.dto.UploadPresignReq;
import com.example.demo.base.attachment.dto.UploadPresignRes;
import com.example.demo.base.attachment.entity.UploadStagingFile;
import com.example.demo.base.attachment.repository.UploadStagingFileRepository;
import com.example.demo.base.enums.StorageProvider;
import com.example.demo.base.enums.UploadStagingStatus;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CopyObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
import software.amazon.awssdk.utils.http.SdkHttpUtils;


import java.time.Duration;
import java.util.List;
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
    public UploadPresignRes presign(UploadPresignReq req, Long id) {
        String contentType = (req.contentType() == null || req.contentType().isBlank())
                ? "application/octet-stream"
                : req.contentType().trim();

        // purpose 정규화 + 기본값
        String purpose = (req.purpose() == null || req.purpose().isBlank())
                ? "COURSE_CONTENT"
                : req.purpose().trim().toUpperCase(Locale.ROOT);

        // 서버에서 목적별 정책 강제 (프론트 accept는 UX용, 보안/정책은 서버가 최종)
        validateByPurpose(purpose, contentType, req.fileSizeBytes(), req.originalFileName(), req.durationSec());

        // 안전한 prefix 매핑(폴더명으로 쓸 거라서 고정 문자열로 매핑 권장)
        String purposePrefix = switch (purpose) {
            case "COURSE_THUMBNAIL" -> "thumbnail";
            case "COURSE_INTRO_VIDEO" -> "intro-video";
            case "COURSE_CONTENT" -> "content";
            case "COURSE_CERT_PROOF" -> "cert-proof";
            case "EXPERT_CERT_PROOF" -> "expert-cert-proof";
            default -> throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid purpose: " + purpose);
        };

        String safeName = req.originalFileName().replaceAll("[\\\\/\\s]+", "_");

        // 목적별로 폴더 분리
        String s3Key = "staging/" + id + "/" + purposePrefix + "/" + UUID.randomUUID() + "_" + safeName;

        UploadStagingFile saved = uploadStagingFileRepository.save(
                UploadStagingFile.builder()
                        .userId(id)
                        .storageProvider(StorageProvider.S3)
                        .s3Key(s3Key)
                        .contentType(contentType)
                        .fileSizeBytes(req.fileSizeBytes())
                        .status(UploadStagingStatus.PRESIGNED)
                        .originalFileName(req.originalFileName())
                        .durationSec(req.durationSec())
                        .build()
        );

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(s3Key)
                .contentType(contentType)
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
                var head = s3Client.headObject(
                        HeadObjectRequest.builder()
                                .bucket(bucket)
                                .key(row.getS3Key())
                                .build()
                );

                // ETag 저장
                String etag = head.eTag(); // 보통 "\"abcd...\"" 형태일 수 있음
                if (etag != null) {
                    etag = etag.replace("\"", "");
                }

                // checksum 컬럼이 NOT NULL이면 여기서 반드시 세팅해야 함
                row.setChecksum(etag);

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

    @Transactional
    public void deleteStaging(Long stagingId) {
        UploadStagingFile row = uploadStagingFileRepository.findById(stagingId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "staging file not found: " + stagingId
                ));

        // S3 삭제(객체 없어도 AWS는 보통 성공처럼 처리됨)
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(row.getS3Key())
                    .build());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "s3 delete failed: stagingId=" + stagingId);
        }

        uploadStagingFileRepository.delete(row);
    }

    /**
     * best-effort: 페이지 이탈 시 여러 건 삭제용
     * - 일부 실패해도 나머지는 최대한 진행하고 DB row는 삭제하는 방향(원하면 정책 바꿔도 됨)
     */
    @Transactional
    public void bulkDelete(List<Long> stagingIds) {
        if (stagingIds == null || stagingIds.isEmpty()) return;

        List<UploadStagingFile> rows = uploadStagingFileRepository.findAllById(stagingIds);

        for (UploadStagingFile row : rows) {
            try {
                s3Client.deleteObject(DeleteObjectRequest.builder()
                        .bucket(bucket)
                        .key(row.getS3Key())
                        .build());
            } catch (Exception e) {
                // 페이지 이탈 cleanup은 best-effort로 무시 (정책상 OK)
            }
        }

        uploadStagingFileRepository.deleteAll(rows);
    }

    private void validateByPurpose(String purpose, String contentType, Long fileSizeBytes, String originalFileName, Integer durationSec) {
        if (fileSizeBytes == null || fileSizeBytes <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "fileSizeBytes is invalid");
        }

        String ct = (contentType == null) ? "" : contentType.trim().toLowerCase(Locale.ROOT);

        String ext = "";
        if (originalFileName != null) {
            int dot = originalFileName.lastIndexOf('.');
            if (dot >= 0 && dot + 1 < originalFileName.length()) {
                ext = originalFileName.substring(dot + 1).toLowerCase(Locale.ROOT);
            }
        }

        boolean isVideo = ct.startsWith("video/")
                || ext.equals("mp4") || ext.equals("webm") || ext.equals("mov") || ext.equals("m4v") || ext.equals("avi") || ext.equals("mkv");

        switch (purpose) {
            case "COURSE_THUMBNAIL" -> {
                boolean mimeOk = ct.startsWith("image/");
                boolean extOk = ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png") || ext.equals("webp");

                if (!(mimeOk || (ct.equals("application/octet-stream") && extOk))) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "thumbnail must be image/*");
                }

                long max = 20L * 1024 * 1024;
                if (fileSizeBytes > max) throw new BusinessException(ErrorCode.BAD_REQUEST, "thumbnail too large");
            }

            case "COURSE_INTRO_VIDEO" -> {
                boolean mimeOk = ct.startsWith("video/");
                boolean extOk = ext.equals("mp4") || ext.equals("webm") || ext.equals("mov");

                if (!(mimeOk || (ct.equals("application/octet-stream") && extOk))) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "intro video must be video/*");
                }

                long max = 300L * 1024 * 1024;
                if (fileSizeBytes > max) throw new BusinessException(ErrorCode.BAD_REQUEST, "intro video too large");

                // ✅ intro는 무조건 영상이니까 durationSec 필수
                if (durationSec == null || durationSec <= 0) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "durationSec is required for intro video");
                }
            }


            case "COURSE_CONTENT" -> {
                boolean mimeOk =
                        ct.startsWith("video/")
                                || ct.equals("application/pdf")
                                || ct.equals("application/zip")
                                || ct.equals("application/x-zip-compressed")
                                || ct.equals("application/vnd.ms-powerpoint")
                                || ct.equals("application/vnd.openxmlformats-officedocument.presentationml.presentation");

                boolean extOk =
                        ext.equals("mp4") || ext.equals("webm")
                                || ext.equals("pdf")
                                || ext.equals("zip")
                                || ext.equals("ppt") || ext.equals("pptx");

                if (!(mimeOk || (ct.equals("application/octet-stream") && extOk))) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "content type not allowed: " + contentType);
                }
                if (isVideo) {
                    if (durationSec == null || durationSec <= 0) {
                        throw new BusinessException(ErrorCode.BAD_REQUEST, "durationSec is required for video content");
                    }
                }

                // (선택) 용량 제한도 필요하면 여기 추가
                // long max = 500L * 1024 * 1024;
                // if (fileSizeBytes > max) throw new BusinessException(ErrorCode.BAD_REQUEST, "content too large");
            }

            case "EXPERT_CERT_PROOF" -> {
                boolean mimeOk =
                        ct.startsWith("image/")
                                || ct.equals("application/pdf")
                                || ct.equals("application/zip")
                                || ct.equals("application/x-zip-compressed")
                                || ct.equals("application/vnd.ms-powerpoint")
                                || ct.equals("application/vnd.openxmlformats-officedocument.presentationml.presentation")
                                || ct.equals("application/msword")
                                || ct.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document");

                boolean extOk =
                        ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png") || ext.equals("webp")
                                || ext.equals("pdf")
                                || ext.equals("zip")
                                || ext.equals("ppt") || ext.equals("pptx")
                                || ext.equals("doc") || ext.equals("docx");

                if (!(mimeOk || (ct.equals("application/octet-stream") && extOk))) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "content type not allowed: " + contentType);
                }
            }

            case "COURSE_CERT_PROOF" -> {
                boolean mimeOk = ct.startsWith("image/") || ct.equals("application/pdf");
                boolean extOk = ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png") || ext.equals("webp") || ext.equals("pdf");

                if (!(mimeOk || (ct.equals("application/octet-stream") && extOk))) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "cert proof must be image/* or application/pdf");
                }
            }

            default -> throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid purpose: " + purpose);
        }
    }

    // 추가 메소드
    /**
     * S3 key를 staging/... -> upload/... 로 이동
     * - COPY는 즉시 수행(커밋 전에 upload 객체 존재 보장)
     * - DELETE(staging)는 afterCommit에 best-effort로 수행(롤백 시 원본 유지)
     */
    public String moveStagingToUpload(String stagingKey) {
        if (stagingKey == null || stagingKey.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "stagingKey is blank");
        }
        if (!stagingKey.startsWith("staging/")) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "not a staging key: " + stagingKey);
        }

        String uploadKey = "upload/" + stagingKey.substring("staging/".length());
        String copySource = bucket + "/" + SdkHttpUtils.urlEncodeIgnoreSlashes(stagingKey);

        // 1) COPY는 커밋 전에 반드시 성공해야 함 (DB가 uploadKey를 가리키는데 객체가 없으면 안 됨)
        try {
            s3Client.copyObject(CopyObjectRequest.builder()
                    .copySource(copySource)
                    .destinationBucket(bucket)
                    .destinationKey(uploadKey)
                    .build());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "s3 copy failed: " + stagingKey);
        }

        // 2) DELETE는 afterCommit에 best-effort (트랜잭션 롤백되면 실행 안 됨)
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        s3Client.deleteObject(DeleteObjectRequest.builder()
                                .bucket(bucket)
                                .key(stagingKey)
                                .build());
                    } catch (Exception ignore) {
                        // best-effort: 실패해도 uploadKey는 존재하므로 "유실"은 아니고 "중복"만 남음
                    }
                }
            });
        } else {
            // 트랜잭션 밖에서 호출되는 경우: 그냥 즉시 삭제
            try {
                s3Client.deleteObject(DeleteObjectRequest.builder()
                        .bucket(bucket)
                        .key(stagingKey)
                        .build());
            } catch (Exception e) {
                // 여기서 던질지/무시할지는 정책 선택. 일단 내부오류로 던짐.
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "s3 delete failed: " + stagingKey);
            }
        }

        return uploadKey;
    }
}