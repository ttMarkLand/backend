package com.example.demo.base.attachment.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.course.dto.PresignDownloadReq;
import com.example.demo.domain.course.dto.PresignDownloadRes;
import com.example.demo.domain.course.entity.CourseAtt;
import com.example.demo.domain.course.repository.CourseAttRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttachmentDownloadService {
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final CourseAttRepository courseAttRepository;
    private final S3Presigner s3Presigner;

    @Value("${aws.s3.bucket}")
    private String bucket;

    @Transactional(readOnly = true)
    public PresignDownloadRes presignDownload(PresignDownloadReq req) {
        if (req == null || req.attIds() == null || req.attIds().isEmpty()) {
            return new PresignDownloadRes(List.of());
        }

        // 중복 제거 + null 제거
        List<Long> ids = req.attIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<CourseAtt> atts = courseAttRepository.findAllById(ids);

        // 요청된 attId가 모두 존재해야 한다면 검증
        Set<Long> found = atts.stream().map(CourseAtt::getId).collect(Collectors.toSet());
        for (Long id : ids) {
            if (!found.contains(id)) {
                throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "attachment not found: " + id);
            }
        }

        Duration ttl = Duration.ofMinutes(10);
        LocalDateTime expiresAtBase = LocalDateTime.now(KST).plus(ttl); // ✅ KST 기준으로 명시

        List<PresignDownloadRes.Item> items = new ArrayList<>(atts.size());
        for (CourseAtt att : atts) {
            String key = att.getS3Key();
            if (key == null || key.isBlank()) {
                throw new BusinessException(ErrorCode.CONFLICT, "s3Key is empty: attId=" + att.getId());
            }

            GetObjectRequest getReq = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .build();

            GetObjectPresignRequest presignReq = GetObjectPresignRequest.builder()
                    .signatureDuration(ttl)
                    .getObjectRequest(getReq)
                    .build();

            var presigned = s3Presigner.presignGetObject(presignReq);

            items.add(new PresignDownloadRes.Item(
                    att.getId(),
                    presigned.url().toString(),
                    expiresAtBase,          // ✅ LocalDateTime 유지
                    att.getContentType()
            ));
        }

        return new PresignDownloadRes(items);
    }
}