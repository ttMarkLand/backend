package com.example.demo.domain.order.entity;

import com.example.demo.base.entity.BasePkEntity;
import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.coupon.entity.Coupon;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString(exclude = {"user", "coupon"})
@Entity
@Table(name = "orders")
@NoArgsConstructor
public class Order extends BasePkEntity {

    @Column(name = "order_code", nullable = false, unique = true, length = 50)
    private String orderCode;

    // FK 컬럼(쓰기용)
    @Column(name = "user_id", nullable = false)
    private Long userId;

    // 연관관계(읽기전용)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_orders_user")
    )
    private User user;

    @CreationTimestamp
    @Column(name = "ordered_at", updatable = false, nullable = false)
    private LocalDateTime orderedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;

    // orders 확장 컬럼들
    @Column(name = "order_type", nullable = false, length = 20)
    private String orderType = "COURSE"; // enum으로 바꿔도 됨(현재는 문자열로 맞춤)

    @Column(name = "scope_key", length = 100)
    private String scopeKey;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Column(name = "total_amount", nullable = false)
    private Long totalAmount;

    // FK 컬럼(쓰기용) - nullable
    @Column(name = "coupon_id")
    private Long couponId;

    // 연관관계(읽기전용) - nullable
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "coupon_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_orders_coupon")
    )
    private Coupon coupon;

    @Column(name = "discount_percent")
    private Long discountPercent;

    @Column(name = "discount_amount")
    private Long discountAmount;

    @Column(name = "paid_amount")
    private Long paidAmount;

    @Column(name = "refunded_amount")
    private Long refundedAmount;
}
