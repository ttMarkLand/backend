package com.example.demo.base.attachment.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.course.dto.PresignDownloadReq;
import com.example.demo.domain.course.dto.PresignDownloadRes;
import com.example.demo.domain.course.entity.CourseAtt;
import com.example.demo.domain.course.repository.CourseAttRepository;
import com.example.demo.domain.expert.entity.ExpertAtt;
import com.example.demo.domain.expert.repository.ExpertAttRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttachmentDownloadService {
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final CourseAttRepository courseAttRepository;
    private final ExpertAttRepository expertAttRepository; // ✅ 추가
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

        // 강의 첨부 + 전문가 첨부 둘 다에서 조회
        List<CourseAtt> courseAtts = courseAttRepository.findAllById(ids);
        List<ExpertAtt> expertAtts = expertAttRepository.findAllById(ids);

        // 둘 중 하나에라도 존재하면 OK, 둘 다 없으면 NOT_FOUND
        Set<Long> found = new HashSet<>();
        found.addAll(courseAtts.stream().map(CourseAtt::getId).collect(Collectors.toSet()));
        found.addAll(expertAtts.stream().map(ExpertAtt::getId).collect(Collectors.toSet()));

        for (Long id : ids) {
            if (!found.contains(id)) {
                throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "attachment not found: " + id);
            }
        }

        Duration ttl = Duration.ofMinutes(10);
        LocalDateTime expiresAtBase = LocalDateTime.now(KST).plus(ttl);

        // 결과 아이템 구성
        List<PresignDownloadRes.Item> items = new ArrayList<>(courseAtts.size() + expertAtts.size());

        for (CourseAtt att : courseAtts) {
            items.add(presignOne(att.getId(), att.getS3Key(), att.getContentType(), ttl, expiresAtBase));
        }
        for (ExpertAtt att : expertAtts) {
            items.add(presignOne(att.getId(), att.getS3Key(), att.getContentType(), ttl, expiresAtBase));
        }

        return new PresignDownloadRes(items);
    }

    private PresignDownloadRes.Item presignOne(
            Long id,
            String key,
            String contentType,
            Duration ttl,
            LocalDateTime expiresAtBase
    ) {
        if (key == null || key.isBlank()) {
            throw new BusinessException(ErrorCode.CONFLICT, "s3Key is empty: attId=" + id);
        }

        GetObjectRequest getReq = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        GetObjectPresignRequest presignReq = GetObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .getObjectRequest(getReq)
                .build();

        PresignedGetObjectRequest presigned = s3Presigner.presignGetObject(presignReq);

        return new PresignDownloadRes.Item(
                id,
                presigned.url().toString(),
                expiresAtBase,
                contentType
        );
    }
}
