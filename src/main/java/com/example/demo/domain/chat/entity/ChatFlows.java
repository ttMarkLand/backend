package com.example.demo.domain.chat.entity;

import com.example.demo.base.enums.NodeType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "chat_flows",
        indexes = {
                @Index(name = "idx_parent_order", columnList = "parent_id, display_order")
        }
)
public class ChatFlows {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // [1] 트리 구조 부모
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", foreignKey = @ForeignKey(name = "fk_chat_flows_parent"))
    @OnDelete(action = OnDeleteAction.CASCADE) // DDL: ON DELETE CASCADE 반영
    private ChatFlows parentId;

    // [2] 흐름 제어 (Next Node)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "next_node_id", foreignKey = @ForeignKey(name = "fk_chat_flows_next_node"))
    @OnDelete(action = OnDeleteAction.SET_NULL) // DDL: ON DELETE SET NULL 반영
    private ChatFlows nextNode;

    // [3] 노드 성격
    @Enumerated(EnumType.STRING)
    @Column(name = "node_type", length = 20, nullable = false)
    private NodeType nodeType;

    // [4] 봇 발화 및 UI
    @Column(name = "response_message", columnDefinition = "TEXT", nullable = false)
    private String responseMessage;

    @Column(name = "button_text", length = 100)
    private String buttonText;

    // [5] 기능 연동
    @Column(name = "action_code", length = 50)
    private String actionCode;

    // Default 설정 (Java 초기화 + DB DDL 반영)
    @Column(name = "display_order")
    @ColumnDefault("0")
    private Integer displayOrder = 0;

    @Column(name = "is_active", nullable = false)
    @ColumnDefault("TRUE")
    private Boolean isActive = true;

    @OneToMany(mappedBy = "parentId", cascade = CascadeType.ALL)
    @OrderBy("displayOrder ASC") // 정렬 조건 추가
    private List<ChatFlows> children = new ArrayList<>();

    // 편의상 생성자 (필요 시 추가)
    public ChatFlows(NodeType nodeType, String responseMessage) {
        this.nodeType = nodeType;
        this.responseMessage = responseMessage;
    }

    // 챗봇 메시지 등록
    public static ChatFlows createForAdmin(
            ChatFlows parent,
            NodeType nodeType,
            String responseMessage,
            String buttonText,
            String actionCode,
            Integer displayOrder,
            Boolean isActive
    ) {
        ChatFlows node = new ChatFlows(nodeType, responseMessage);
        node.parentId = parent; // 필드명이 parentId(객체)인 현재 구조 그대로 사용
        node.buttonText = buttonText;
        node.actionCode = actionCode;
        node.displayOrder = (displayOrder != null) ? displayOrder : 0;
        node.isActive = (isActive != null) ? isActive : true;
        return node;
    }

    // 챗봇 메시지 수정
    public void updateForAdmin(
            NodeType nodeType,
            String responseMessage,
            String buttonText,
            String actionCode,
            Integer displayOrder,
            Boolean isActive
    ) {
        this.nodeType = nodeType;
        this.responseMessage = responseMessage;
        this.buttonText = buttonText;
        this.actionCode = actionCode;
        this.displayOrder = (displayOrder != null) ? displayOrder : 0;
        this.isActive = (isActive != null) ? isActive : true;
    }
}
