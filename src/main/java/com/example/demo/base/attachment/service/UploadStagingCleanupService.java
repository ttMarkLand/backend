package com.example.demo.base.attachment.service;

import com.example.demo.base.attachment.entity.UploadStagingFile;
import com.example.demo.base.attachment.repository.UploadStagingFileRepository;
import com.example.demo.base.enums.UploadStagingStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UploadStagingCleanupService {

    private final UploadStagingFileRepository uploadStagingFileRepository;
    private final S3Client s3Client;

    @Value("${app.upload.staging.bucket}")
    private String bucket;

    @Value("${app.upload.staging.prefix:staging/}")
    private String prefix;

    @Value("${app.upload.staging.cleanup.batchSize:200}")
    private int batchSize;

    /**
     * 만료된 staging 파일을 batchSize 만큼 정리
     */
    public void cleanupExpiredBatch() {
        LocalDateTime now = LocalDateTime.now();

        List<Long> ids = uploadStagingFileRepository.findExpiredIds(
                now,
                UploadStagingStatus.UPLOADED,
                PageRequest.of(0, batchSize)
        );

        for (Long id : ids) cleanupOne(id);
    }

    /**
     * 단건 정리: S3 삭제 -> DB 삭제
     * (중복 실행되어도 S3 delete는 멱등이라 보통 안전)
     */
    public void cleanupOne(Long id) {
        UploadStagingFile f = uploadStagingFileRepository.findById(id).orElse(null);
        if (f == null) return;

        // 사고 방지: staging prefix 아닌 건 절대 지우지 않음
        if (f.getS3Key() == null || !f.getS3Key().startsWith(prefix)) return;

        // 1) S3 삭제(이미 없어도 문제 없는 방향)
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(f.getS3Key())
                    .build());
        } catch (Exception e) {
            // 실패하면 DB는 남겨서 다음 스케줄에서 재시도되게 둠
            return;
        }

        // 2) DB 삭제
        deleteRow(id);
    }

    @Transactional
    protected void deleteRow(Long id) {
        uploadStagingFileRepository.deleteById(id);
    }
}
