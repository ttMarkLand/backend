package com.example.demo.domain.order.expert.entity;

import com.example.demo.base.entity.BaseAttEntity;
import com.example.demo.base.enums.StorageProvider;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@ToString(exclude = "expertApplication")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "expert_application_att")
public class ExpertAtt extends BaseAttEntity {

    // ✅ FK 컬럼(쓰기용)
    @Column(name = "expert_application_id", nullable = false)
    private Long expertApplicationId;

    // ✅ 연관관계(읽기용)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "expert_application_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_expert_application_att_expert_application")
    )
    private ExpertApplication expertApplication;

    @Builder
    private ExpertAtt(
            Long expertApplicationId,
            StorageProvider storageProvider,
            String originalFileName,
            String s3Key,
            String contentType,
            Long fileSizeBytes,
            String checksum
    ) {
        this.expertApplicationId = expertApplicationId;

        // ✅ BaseAttEntity(부모) 필드 세팅
        this.setStorageProvider(storageProvider);
        this.setOriginalFileName(originalFileName);
        this.setS3Key(s3Key);
        this.setContentType(contentType);
        this.setFileSizeBytes(fileSizeBytes);
        this.setChecksum(checksum);
    }
}
