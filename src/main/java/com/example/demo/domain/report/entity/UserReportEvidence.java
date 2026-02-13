package com.example.demo.domain.report.entity;

import com.example.demo.base.entity.BasePkEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
        name = "user_report_evidences",
        indexes = {
                @Index(name = "idx_user_report_evidences_report_id", columnList = "report_id"),
                @Index(name = "idx_user_report_evidences_target", columnList = "target_type,target_id")
        }
)
public class UserReportEvidence extends BasePkEntity {

    @Column(name = "report_id", nullable = false)
    private Long reportId;

    @Column(name = "target_type", nullable = false, length = 20)
    private String targetType;

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @Column(name = "author_id")
    private Long authorId;

    @Column(name = "author_nickname", length = 80)
    private String authorNickname;

    @Column(name = "content_title", length = 255)
    private String contentTitle;

    @Lob
    @Column(name = "content_text", columnDefinition = "TEXT")
    private String contentText;

    @Column(name = "content_url", length = 500)
    private String contentUrl;

    @Column(name = "attachments_json", columnDefinition = "json")
    private String attachmentsJson;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    private UserReportEvidence(
            Long reportId,
            String targetType,
            Long targetId,
            Long authorId,
            String authorNickname,
            String contentTitle,
            String contentText,
            String contentUrl,
            String attachmentsJson,
            LocalDateTime createdAt
    ) {
        this.reportId = reportId;
        this.targetType = targetType;
        this.targetId = targetId;
        this.authorId = authorId;
        this.authorNickname = authorNickname;
        this.contentTitle = contentTitle;
        this.contentText = contentText;
        this.contentUrl = contentUrl;
        this.attachmentsJson = attachmentsJson;
        this.createdAt = createdAt;
    }

    public static UserReportEvidence of(
            Long reportId,
            String targetType,
            Long targetId,
            Long authorId,
            String authorNickname,
            String contentTitle,
            String contentText,
            String contentUrl,
            String attachmentsJson,
            LocalDateTime createdAt
    ) {
        return new UserReportEvidence(
                reportId,
                targetType,
                targetId,
                authorId,
                authorNickname,
                contentTitle,
                contentText,
                contentUrl,
                attachmentsJson,
                createdAt
        );
    }
}
