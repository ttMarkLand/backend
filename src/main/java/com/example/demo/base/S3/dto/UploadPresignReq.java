package com.example.demo.base.S3.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UploadPresignReq {
    private Long uploadBy;             // TODO: 로그인 붙이면 제거(서버에서 추출)
    private String originalFileName;
    private String contentType;
    private Long fileSizeBytes;
}
