package com.example.demo.domain.chat.dto;

import com.example.demo.base.enums.NodeType;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatFlowsDto {

    private Long id;

    // 객체 대신 ID만 전달 (Flatting)
    private Long parentId;
    private Long nextNodeId;

    private NodeType nodeType;
    private String responseMessage;
    private String buttonText;
    private String actionCode;
    private Integer displayOrder;
    private Boolean isActive;

    // [핵심] 자식 노드들을 담을 리스트
    // MapStruct가 ChatFlows의 children(Entity)을 이 리스트로 자동 변환
    private List<ChatFlowsDto> children;
}