package com.example.demo.domain.auth.entity;

import com.example.demo.base.entity.BasePkEntity;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"user", "role"})
@Entity
@Builder
@AllArgsConstructor
@Table(
        name = "user_roles",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_user_role_mapping", columnNames = {"user_id", "role_id"})
        },
        indexes = {
                @Index(name = "idx_user_roles_user_id", columnList = "user_id"),
                @Index(name = "idx_user_roles_role_id", columnList = "role_id")
        }
)
/* 유저-역할 매핑테이블 */
public class UserRoles extends BasePkEntity {

    // [수정] 단순 ID 필드는 읽기 전용으로 변경 (insertable = false, updatable = false 추가)
    @Column(name = "user_id", nullable = false, insertable = false, updatable = false)
    private Long userId;

    // [수정] 단순 ID 필드는 읽기 전용으로 변경
    @Column(name = "role_id", nullable = false, insertable = false, updatable = false)
    private Long roleId;

    @Column(name = "granted_at", nullable = false)
    private LocalDateTime grantedAt;

    // [수정] 연관관계 필드를 쓰기 가능하게 변경 (insertable, updatable 속성 제거)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_mapping_user")
    )
    private User user;

    // [수정] 연관관계 필드를 쓰기 가능하게 변경
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "role_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_mapping_role")
    )
    private Roles role;

    @PrePersist
    void prePersist() {
        if (grantedAt == null) {
            grantedAt = LocalDateTime.now();
        }
    }
}