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
        // ✅ s3_key 255 제한 방어: 파일명 길이 truncate
        safeName = truncateFileName(safeName, 140);

        String uuid = UUID.randomUUID().toString().replace("-", "");
        String s3Key = "staging/" + userId + "/bp/" + uuid + "_" + safeName; // 짧게

        UploadStagingFile saved = uploadStagingFileRepository.save(
                UploadStagingFile.builder()
                        .userId(userId)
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

        // ✅ post_attachment 임시 row 생성 (attachment_id = stagingId)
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
        // staging 삭제(기존 로직 재사용)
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

        List<UploadStagingFile> stagings = uploadStagingFileRepository.findAllById(ids);

        Map<Long, UploadStagingFile> stagingMap = new HashMap<>();
        for (UploadStagingFile s : stagings) stagingMap.put(s.getId(), s);

        for (int i = 0; i < ids.size(); i++) {
            Long attachmentId = ids.get(i);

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

            // staging -> upload 이동 (기존 move 로직 재사용)
            String uploadKey = attService.moveStagingToUpload(staging.getS3Key());

            boolean isImage = staging.getContentType() != null && staging.getContentType().toLowerCase(Locale.ROOT).startsWith("image/");
            String checksum = staging.getChecksum();
            if (checksum != null && checksum.length() > 64) checksum = checksum.substring(0, 64);

            int updated = postAttCommandRepository.finalizeToPost(
                    attachmentId,
                    postId,
                    uploadKey,
                    checksum,
                    isImage,
                    i
            );

            if (updated == 0) {
                throw new BusinessException(ErrorCode.CONFLICT, "post_attachment row not found: " + attachmentId);
            }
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
                        || ct.equals("application/octet-stream"); // ext로 보완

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
        // 확장자 보존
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