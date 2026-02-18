// /src/main/java/com/example/demo/base/attachment/entity/UploadStagingFile.java
package com.example.demo.base.attachment.entity;

import com.example.demo.base.entity.BasePkEntity;
import com.example.demo.base.enums.StorageProvider;
import com.example.demo.base.enums.UploadStagingStatus;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
        name = "upload_staging_files",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_upload_staging_files_s3_key",
                        columnNames = {"s3_key"}
                )
        },
        indexes = {
                @Index(name = "idx_upload_staging_files_upload_by", columnList = "upload_by"),
                @Index(name = "idx_upload_staging_files_expires_at", columnList = "expires_at")
        }
)
public class UploadStagingFile extends BasePkEntity {

    @Column(name = "upload_by", nullable = false)
    private Long uploadById;

    // 연관관계(읽기전용)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "upload_by",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_upload_staging_files_user")
    )
    private User uploadBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "storage_provider", nullable = false, length = 30)
    private StorageProvider storageProvider;

    @Column(name = "s3_key", nullable = false, length = 500)
    private String s3Key;

    @Column(name = "content_type", nullable = false, length = 255)
    private String contentType;

    @Column(name = "file_size_bytes", nullable = false)
    private Long fileSizeBytes;

    // 스펙에서 NOT NULL 아니었으니 nullable 허용
    @Column(name = "checksum", length = 255)
    private String checksum;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UploadStagingStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "duration_sec")
    private Integer durationSec;

    @Builder
    private UploadStagingFile(
            Long userId,
            StorageProvider storageProvider,
            String s3Key,
            String contentType,
            Long fileSizeBytes,
            String checksum,
            UploadStagingStatus status,
            LocalDateTime expiresAt,
            String originalFileName,
            Integer durationSec
    ) {
        this.uploadById = userId;
        this.storageProvider = storageProvider;
        this.s3Key = s3Key;
        this.contentType = contentType;
        this.fileSizeBytes = fileSizeBytes;
        this.checksum = checksum;
        this.status = status;
        this.expiresAt = expiresAt;
        this.originalFileName = originalFileName;
        this.durationSec = durationSec;
    }

    @PrePersist
    void prePersist() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
        if (this.expiresAt == null) this.expiresAt = this.createdAt.plusDays(1);
        if (this.status == null) this.status = UploadStagingStatus.PRESIGNED;
        if (this.storageProvider == null) this.storageProvider = StorageProvider.S3 ;
    }
}
