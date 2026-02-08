// src/main/java/com/example/demo/domain/chat/service/ChatAttachmentPresignService.java
package com.example.demo.domain.chat.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.chat.dto.ChatAttachmentPresignDownloadReq;
import com.example.demo.domain.chat.dto.ChatAttachmentPresignDownloadRes;
import com.example.demo.domain.chat.dto.ChatAttachmentPresignReq;
import com.example.demo.domain.chat.dto.ChatAttachmentPresignRes;
import com.example.demo.domain.chat.dto.ChatSessionAccessView;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatAttachmentPresignService {

    private final S3Presigner s3Presigner;
    private final ChatSessionAccessService chatSessionAccessService;

    @Value("${aws.s3.bucket}")
    private String bucket;

    private static final long MAX_BYTES = 100L * 1024 * 1024; // 100MB (원하면 조정)

    public ChatAttachmentPresignRes presignUpload(ChatAttachmentPresignReq req, Long myUserId, boolean isCounselor) {
        // ✅ 수락 전이면 presign 자체를 막아야 함
        ChatSessionAccessView session = chatSessionAccessService.mustGetAccessView(req.roomId());
        if (!chatSessionAccessService.canSendMessage(session, isCounselor, myUserId)) {
            throw new BusinessException(ErrorCode.CONFLICT, "session not active");
        }

        if (req.fileSizeBytes() > MAX_BYTES) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "file too large");
        }

        String contentType = (req.contentType() == null || req.contentType().isBlank())
                ? "application/octet-stream"
                : req.contentType().trim();

        // 파일명 안전화
        String safeName = req.fileName().replaceAll("[\\\\/\\s]+", "_");
        String key = "chat/" + req.roomId() + "/" + UUID.randomUUID() + "_" + safeName;

        PutObjectRequest put = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignReq = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(10))
                .putObjectRequest(put)
                .build();

        String uploadUrl = s3Presigner.presignPutObject(presignReq).url().toString();
        return new ChatAttachmentPresignRes(uploadUrl, key);
    }

    public ChatAttachmentPresignDownloadRes presignDownload(ChatAttachmentPresignDownloadReq req, Long myUserId, boolean isCounselor) {
        // ✅ 방 접근권한 확인 (수락 전이라도 "내가 그 방 참가자"면 다운로드 허용할지 정책 선택 가능)
        // 여기서는 안전하게: active 상태만 허용
        ChatSessionAccessView session = chatSessionAccessService.mustGetAccessView(req.roomId());
        if (!chatSessionAccessService.canSendMessage(session, isCounselor, myUserId)) {
            throw new BusinessException(ErrorCode.CONFLICT, "session not active");
        }

        List<String> keys = req.s3Keys();
        List<ChatAttachmentPresignDownloadRes.Item> items = new ArrayList<>(keys.size());
        Duration ttl = Duration.ofMinutes(10);
        Instant expiresAt = Instant.now().plus(ttl);

        for (String key : keys) {
            if (key == null || key.isBlank()) continue;

            // ✅ key prefix 강제 (다른 파일 탈취 방지)
            String prefix = "chat/" + req.roomId() + "/";
            if (!key.startsWith(prefix)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid s3Key");
            }

            GetObjectRequest getReq = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .build();

            GetObjectPresignRequest presignReq = GetObjectPresignRequest.builder()
                    .signatureDuration(ttl)
                    .getObjectRequest(getReq)
                    .build();

            String url = s3Presigner.presignGetObject(presignReq).url().toString();
            items.add(new ChatAttachmentPresignDownloadRes.Item(key, url, expiresAt));
        }

        return new ChatAttachmentPresignDownloadRes(items);
    }
}
