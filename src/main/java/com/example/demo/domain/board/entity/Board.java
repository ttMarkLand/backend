package com.example.demo.domain.board.entity;

import com.example.demo.base.entity.BasePkEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString
@Entity
@Table(
        name = "board",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_board_board_code", columnNames = {"board_code"})
        },
        indexes = {
                @Index(name = "ix_board_module_active", columnList = "module_code, is_active")
        }
)
@AttributeOverride(name = "id", column = @Column(name = "board_id"))
public class Board extends BasePkEntity {

    @Column(name = "board_code", nullable = false, length = 30)
    private String boardCode;

    @Column(name = "board_name", nullable = false, length = 50)
    private String boardName;

    @Column(name = "is_active", nullable = false, columnDefinition = "TINYINT(1)")
    @ColumnDefault("1")
    private Boolean isActive = true;

    // ✅ 추가: 모듈 식별자
    @Column(name = "module_code", nullable = false, length = 30)
    @ColumnDefault("'COMMUNITY'")
    private String moduleCode = "COMMUNITY";
}
