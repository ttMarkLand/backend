package com.example.demo.domain.board.cotroller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.board.entity.PostAtt;
import com.example.demo.domain.board.repository.PostAttRepository;
import com.example.demo.domain.board.service.PostAttachmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/post-attachments")
public class PostAttachmentController {

    private final PostAttachmentService postAttachmentService;
    private final PostAttRepository postAttRepository;
    private final S3Presigner s3Presigner;

    @Value("${aws.s3.bucket}")
    private String bucket;

    @PostMapping("/presign")
    public PostAttachmentService.PostAttachmentPresignRes presign(
            @RequestBody @Valid PostAttachmentService.PostAttachmentPresignReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        return postAttachmentService.presign(req, user.getId());
    }

    @DeleteMapping("/staging/{attachmentId}")
    public void deleteStaging(
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        // 권한 체크(업로더)까지 하려면 staging 조회 후 확인하는 로직을 추가하면 됨
        postAttachmentService.deleteStagingAndTempRow(attachmentId);
    }

    @GetMapping("/{attachmentId}/file")
    public ResponseEntity<Void> file(
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        PostAtt att = postAttRepository.findById(attachmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "attachment not found"));

        // temp면 로그인 사용자만 허용(최소 방어)
        if (Boolean.TRUE.equals(att.getIsTemp())) {
            if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }

        String url = presignGet(att.getS3Key(), Duration.ofMinutes(10));
        return ResponseEntity.status(302).header(HttpHeaders.LOCATION, url).build();
    }

    @GetMapping("/{attachmentId}/download")
    public ResponseEntity<Void> download(
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        PostAtt att = postAttRepository.findById(attachmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "attachment not found"));

        if (Boolean.TRUE.equals(att.getIsTemp())) {
            if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }

        String filename = att.getOriginalFileName() == null ? "file" : att.getOriginalFileName();
        String cd = "attachment; filename*=UTF-8''" + URLEncoder.encode(filename, StandardCharsets.UTF_8);

        GetObjectRequest getReq = GetObjectRequest.builder()
                .bucket(bucket)
                .key(att.getS3Key())
                .responseContentDisposition(cd)
                .build();

        GetObjectPresignRequest presignReq = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(10))
                .getObjectRequest(getReq)
                .build();

        String url = s3Presigner.presignGetObject(presignReq).url().toString();
        return ResponseEntity.status(302).location(URI.create(url)).build();
    }

    private String presignGet(String key, Duration ttl) {
        GetObjectRequest getReq = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        GetObjectPresignRequest presignReq = GetObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .getObjectRequest(getReq)
                .build();

        return s3Presigner.presignGetObject(presignReq).url().toString();
    }
}