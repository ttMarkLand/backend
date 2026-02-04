package com.example.demo.domain.user.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.base.enums.OAuthProvider;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "user_oauth_accounts",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_oauth_provider_id", columnNames = {"provider", "provider_user_id"}),
                @UniqueConstraint(name = "uq_oauth_user_provider", columnNames = {"user_id", "provider"})
        },
        indexes = {
                @Index(name = "idx_oauth_user_id", columnList = "user_id")
        }
)
@Getter @Setter @NoArgsConstructor
@ToString(exclude = "user")
/* 소셜 로그인 테이블 */
public class UserOauthAccounts extends BaseTimeEntity {


    // users 엔티티 연관관계 (같은 user_id 컬럼을 사용하므로 읽기 전용으로 매핑, setter로 set 안됨.)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_oauth_user"))
    private User user;
    // provider VARCHAR(20) NOT NULL
    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 20)
    private OAuthProvider provider;

    // provider_user_id VARCHAR(255) NOT NULL
    @Column(name = "provider_user_id", nullable = false, length = 255)
    private String providerUserId;

    // provider_email VARCHAR(100) NULL
    @Column(name = "provider_email", length = 100)
    private String providerEmail;

    // provider_email_verified BOOLEAN NOT NULL DEFAULT FALSE
    @Column(name = "provider_email_verified", nullable = false)
    private Boolean providerEmailVerified = Boolean.FALSE;

    @Column(name = "linked_at", nullable = false)
    private LocalDateTime linkedAt = LocalDateTime.now();



}