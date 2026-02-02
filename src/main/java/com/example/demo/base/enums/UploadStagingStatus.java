package com.example.demo.base.enums;

public enum UploadStagingStatus {
    PRESIGNED,  // presign 발급됨(업로드 대기)
    UPLOADED,   // 서버가 업로드 존재를 확인함
    FAILED     // 실패
}
