package com.example.demo.base.attachment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;

@Service
@RequiredArgsConstructor
public class AttDeleteService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucket;

    private String normalizeKey(String s3Key) {
        if (s3Key == null || s3Key.isBlank()) {
            throw new IllegalArgumentException("s3Key is blank");
        }
        // URL이 들어오면 path에서 key만 추출 (버킷 포함 가능성도 방어)
        if (s3Key.startsWith("http://") || s3Key.startsWith("https://")) {
            try {
                java.net.URI uri = java.net.URI.create(s3Key);
                String path = uri.getPath(); // "/bucket/key..." 또는 "/key..."
                if (path == null) throw new IllegalArgumentException("invalid s3 url");
                // "/bucket/"로 시작하면 버킷 제거
                String normalized = path.startsWith("/" + bucket + "/")
                        ? path.substring(("/" + bucket + "/").length())
                        : path.startsWith("/") ? path.substring(1) : path;
                return java.net.URLDecoder.decode(normalized, java.nio.charset.StandardCharsets.UTF_8);
            } catch (Exception e) {
                throw new IllegalArgumentException("invalid s3Key(url)", e);
            }
        }
        // 앞에 '/' 붙여 저장한 경우 제거
        return s3Key.startsWith("/") ? s3Key.substring(1) : s3Key;
    }


    public void delete(String originalS3Key){
        String s3Key = normalizeKey(originalS3Key);

        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucket)
                .key(s3Key)
                .build());
    }
}
