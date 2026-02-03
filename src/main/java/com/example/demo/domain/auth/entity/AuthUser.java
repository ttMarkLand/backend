package com.example.demo.domain.auth.entity;

import com.example.demo.base.entity.BaseAuditEntity;
import com.example.demo.base.entity.BasePkEntity;
import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
@ToString(exclude = "user")
@Entity
@Table(
        name = "user_auth",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_user_auth_login_id", columnNames = {"login_id"})
        }
)
public class AuthUser extends BaseAuditEntity {
    // users.id를 그대로 PK로 사용 (PK 공유)
    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "login_id", length = 64, unique = true)
    private String loginId; // 소셜만 쓰면 null 가능

    @Column(name = "password_hash")
    private String passwordHash; // 소셜만 쓰면 null 가능

    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_user_auth_user"))
    private User user;

    public void updatePassword(String encodePassword) {
        this.passwordHash = encodePassword;
        this.passwordChangedAt = LocalDateTime.now();
    }
}