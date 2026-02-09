package com.example.demo.domain.chat.document;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageAttachment {
    private String attachmentId;
    private String fileName;
    private String url;         // S3 or CDN URL
    private String contentType; // image/png, application/pdf ...
    private Long fileSizeBytes;
}
