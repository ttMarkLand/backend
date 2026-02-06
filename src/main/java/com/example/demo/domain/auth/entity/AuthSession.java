package com.example.demo.domain.auth.entity;

import com.example.demo.base.entity.BasePkEntity;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "user")
@Entity
@Table(
        name = "auth_session",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_auth_session_refresh_hash", columnNames = {"refresh_hash"})
        },
        indexes = {
                @Index(name = "idx_auth_session_user_id", columnList = "user_id"),
                @Index(name = "idx_auth_session_user_device", columnList = "user_id, device_id"),
                @Index(name = "idx_auth_session_expires_at", columnList = "expires_at"),
                @Index(name = "idx_auth_session_last_used_at", columnList = "last_used_at")
        }
)
public class AuthSession extends BasePkEntity {

    // 쓰기 주인: user_id
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "refresh_hash", nullable = false, columnDefinition = "char(64)")
    private String refreshHash;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Column(name = "replaced_by_hash", columnDefinition = "char(64)")
    private String replacedByHash;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;

    // 읽기용 연관관계
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_auth_session_user")
    )
    private User user;

    @Builder
    public AuthSession(Long userId, String refreshHash, LocalDateTime expiresAt, LocalDateTime revokedAt, String replacedByHash, LocalDateTime createdAt, LocalDateTime lastUsedAt, User user) {
        this.userId = userId;
        this.refreshHash = refreshHash;
        this.expiresAt = expiresAt;
        this.revokedAt = revokedAt;
        this.replacedByHash = replacedByHash;
        this.createdAt = createdAt;
        this.lastUsedAt = lastUsedAt;
        this.user = user;
    }

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}