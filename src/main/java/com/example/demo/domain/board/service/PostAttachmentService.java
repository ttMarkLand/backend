package com.example.demo.domain.board.service;

import com.example.demo.base.attachment.entity.UploadStagingFile;
import com.example.demo.base.attachment.repository.UploadStagingFileRepository;
import com.example.demo.base.attachment.service.AttService;
import com.example.demo.base.enums.StorageProvider;
import com.example.demo.base.enums.UploadStagingStatus;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.board.dto.BoardDtos.AttachmentRes;
import com.example.demo.domain.board.entity.PostAtt;
import com.example.demo.domain.board.repository.PostAttCommandRepository;
import com.example.demo.domain.board.repository.PostAttRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PostAttachmentService {

    private final UploadStagingFileRepository uploadStagingFileRepository;
    private final PostAttCommandRepository postAttCommandRepository;
    private final PostAttRepository postAttRepository;
    private final S3Presigner s3Presigner;
    private final S3Client s3Client; // 추가 (삭제용)
    private final AttService attService;

    @Value("${aws.s3.bucket}")
    private String bucket;

    public record PostAttachmentPresignReq(
            String originalFileName,
            String contentType,
            Long fileSizeBytes
    ) {}

    public record PostAttachmentPresignRes(
            Long attachmentId,   // = stagingId
            String uploadUrl,
            String s3Key,
            String fileUrl,
            String contentType,
            Boolean isImage
    ) {}

    @Transactional
    public PostAttachmentPresignRes presign(PostAttachmentPresignReq req, Long userId) {
        if (req == null || req.originalFileName() == null || req.originalFileName().isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "originalFileName is blank");
        }
        if (req.fileSizeBytes() == null || req.fileSizeBytes() <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "fileSizeBytes invalid");
        }

        String contentType = (req.contentType() == null || req.contentType().isBlank())
                ? "application/octet-stream"
                : req.contentType().trim();

        validateBoardAttachment(contentType, req.originalFileName());

        String safeName = sanitizeFileName(req.originalFileName());
        safeName = truncateFileName(safeName, 140);

        String uuid = UUID.randomUUID().toString().replace("-", "");
        String s3Key = "staging/" + userId + "/bp/" + uuid + "_" + safeName;

        UploadStagingFile saved = uploadStagingFileRepository.save(
                UploadStagingFile.builder()
                        .userId(userId) // UploadStagingFile builder 파라미터 이름이 userId지만 내부는 uploadById에 세팅됨
                        .storageProvider(StorageProvider.S3)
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
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(10))
                .putObjectRequest(putObjectRequest)
                .build();

        String uploadUrl = s3Presigner.presignPutObject(presignRequest).url().toString();

        boolean isImage = contentType.toLowerCase(Locale.ROOT).startsWith("image/");
        String fileUrl = "/api/post-attachments/" + saved.getId() + "/file";

        postAttCommandRepository.insertTemp(
                saved.getId(),
                req.originalFileName(),
                "S3",
                s3Key,
                contentType,
                req.fileSizeBytes(),
                "",
                LocalDateTime.now(),
                fileUrl,
                isImage
        );

        return new PostAttachmentPresignRes(
                saved.getId(),
                uploadUrl,
                s3Key,
                fileUrl,
                contentType,
                isImage
        );
    }

    @Transactional
    public void deleteStagingAndTempRow(Long attachmentId) {
        // staging 삭제(기존 로직 재사용) -> 보통 staging s3Key 삭제 포함
        attService.deleteStaging(attachmentId);
        // post_attachment 임시 row 삭제
        postAttCommandRepository.deleteById(attachmentId);
    }

    @Transactional
    public void attachToPost(Long postId, Long authorId, List<Long> attachmentIds) {
        if (attachmentIds == null || attachmentIds.isEmpty()) return;

        List<Long> ids = attachmentIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        // 1) post_attachment에 이미 존재하는지 먼저 확인 (idempotent)
        Map<Long, PostAtt> attMap = new HashMap<>();
        for (PostAtt a : postAttRepository.findAllById(ids)) {
            attMap.put(a.getId(), a);
        }

        // 2) staging도 조회 (새로 업로드된 것들만 처리)
        List<UploadStagingFile> stagings = uploadStagingFileRepository.findAllById(ids);
        Map<Long, UploadStagingFile> stagingMap = new HashMap<>();
        for (UploadStagingFile s : stagings) stagingMap.put(s.getId(), s);

        int sort = 0;
        for (Long attachmentId : ids) {

            PostAtt existing = attMap.get(attachmentId);

            // 이미 finalize된 첨부면 스킵 (수정/재저장 시 핵심)
            if (existing != null && Boolean.FALSE.equals(existing.getIsTemp())) {
                // 다른 글에 붙은 첨부를 재사용하려는 시도는 차단
                if (existing.getPostId() != null && !Objects.equals(existing.getPostId(), postId)) {
                    throw new BusinessException(ErrorCode.FORBIDDEN, "attachment belongs to another post: " + attachmentId);
                }

                // 같은 글이면 그냥 sortOrder만 맞춰주고 스킵
                existing.setPostId(postId);
                existing.setSortOrder(sort++);
                continue;
            }

            // temp row가 없으면 이상(attachToPost는 staging 기반이어야 함)
            UploadStagingFile staging = stagingMap.get(attachmentId);
            if (staging == null) {
                throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "staging not found: " + attachmentId);
            }

            if (!Objects.equals(staging.getUploadById(), authorId)) {
                throw new BusinessException(ErrorCode.FORBIDDEN, "attachment owner mismatch: " + attachmentId);
            }
            if (staging.getStatus() != UploadStagingStatus.UPLOADED) {
                throw new BusinessException(ErrorCode.CONFLICT, "attachment not uploaded yet: " + attachmentId);
            }

            // staging -> upload 이동
            String uploadKey = attService.moveStagingToUpload(staging.getS3Key());

            boolean isImage = staging.getContentType() != null
                    && staging.getContentType().toLowerCase(Locale.ROOT).startsWith("image/");
            String checksum = staging.getChecksum();
            if (checksum != null && checksum.length() > 64) checksum = checksum.substring(0, 64);

            int updated = postAttCommandRepository.finalizeToPost(
                    attachmentId,
                    postId,
                    uploadKey,
                    checksum,
                    isImage,
                    sort++
            );

            if (updated == 0) {
                throw new BusinessException(ErrorCode.CONFLICT, "post_attachment row not found: " + attachmentId);
            }

            // ✅ (선택) staging row 상태도 갱신해서 재처리 가능성 줄이기
            staging.setS3Key(uploadKey);
            staging.setStatus(UploadStagingStatus.UPLOADED); // enum에 없으면 너 enum에 맞춰 변경
            // 저장은 JPA dirty checking으로 반영
        }
    }

    @Transactional(readOnly = true)
    public List<AttachmentRes> findAttachments(Long postId) {
        return postAttRepository.findByPostIdOrderBySortOrderAsc(postId).stream()
                .map(a -> new AttachmentRes(
                        a.getId(),
                        a.getOriginalFileName(),
                        a.getFileUrl(),
                        a.getIsImage(),
                        a.getSortOrder(),
                        a.getContentType()
                ))
                .toList();
    }

    // 게시글 삭제 시 첨부(S3 포함) 같이 삭제
    @Transactional
    public void deleteAllByPostId(Long postId) {
        if (postId == null) return;

        List<PostAtt> atts = postAttRepository.findByPostIdOrderBySortOrderAsc(postId);
        if (atts.isEmpty()) return;

        for (PostAtt att : atts) {
            deleteS3Quiet(att.getS3Key());
        }

        postAttRepository.deleteAll(atts);
    }

    private void deleteS3Quiet(String key) {
        if (key == null || key.isBlank()) return;
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (Exception ignored) {
            // 운영이면 log 권장
        }
    }

    // ---------------- validation helpers ----------------

    private void validateBoardAttachment(String contentType, String originalFileName) {
        String ct = (contentType == null) ? "" : contentType.toLowerCase(Locale.ROOT);
        String ext = "";
        int dot = originalFileName.lastIndexOf('.');
        if (dot >= 0 && dot + 1 < originalFileName.length()) {
            ext = originalFileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        }

        boolean isImage = ct.startsWith("image/") || Set.of("jpg","jpeg","png","webp","gif").contains(ext);
        boolean isDoc = Set.of("pdf","zip","ppt","pptx","doc","docx","xls","xlsx","hwp","hwpx","txt","csv").contains(ext);

        boolean mimeOk =
                ct.startsWith("image/")
                        || ct.equals("application/pdf")
                        || ct.equals("application/zip")
                        || ct.equals("application/x-zip-compressed")
                        || ct.equals("application/vnd.ms-powerpoint")
                        || ct.equals("application/vnd.openxmlformats-officedocument.presentationml.presentation")
                        || ct.equals("application/msword")
                        || ct.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                        || ct.equals("application/vnd.ms-excel")
                        || ct.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                        || ct.equals("text/plain")
                        || ct.equals("text/csv")
                        || ct.equals("application/octet-stream");

        if (!(mimeOk && (isImage || isDoc))) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "file type not allowed: " + contentType);
        }
    }

    private String sanitizeFileName(String name) {
        return name.replaceAll("[\\\\/\\s]+", "_");
    }

    private String truncateFileName(String name, int maxLen) {
        if (name == null) return "";
        if (name.length() <= maxLen) return name;
        int dot = name.lastIndexOf('.');
        if (dot > 0 && dot < name.length() - 1) {
            String base = name.substring(0, dot);
            String ext = name.substring(dot);
            int allowBase = Math.max(1, maxLen - ext.length());
            return base.substring(0, Math.min(base.length(), allowBase)) + ext;
        }
        return name.substring(0, maxLen);
    }
}