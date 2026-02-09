package com.example.demo.domain.auth.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.base.enums.OAuthProvider;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "pending_social_auth",
        uniqueConstraints = @UniqueConstraint(name = "uq_pending_token_hash", columnNames = "token_hash"),
        indexes = {
                @Index(name = "idx_pending_expires_at", columnList = "expires_at"),
                @Index(name = "idx_pending_used_at", columnList = "used_at")
        }
)
public class PendingSocialAuth extends BaseTimeEntity {

    @Column(name = "token_hash", nullable = false, length = 64, columnDefinition = "CHAR(64)")
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 20)
    private OAuthProvider provider;

    @Column(name = "provider_user_id", nullable = false, length = 255)
    private String providerUserId;

    @Column(name = "provider_email", length = 255)
    private String providerEmail;

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    public boolean isExpired(LocalDateTime now) {
        return expiresAt.isBefore(now);
    }

    public boolean isUsed() {
        return usedAt != null;
    }
}
