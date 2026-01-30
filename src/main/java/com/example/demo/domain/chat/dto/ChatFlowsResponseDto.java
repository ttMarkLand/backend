package com.example.demo.domain.chat.dto;

import com.example.demo.base.enums.NodeType;
import com.example.demo.domain.chat.entity.ChatFlows;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatFlowsResponseDto {
    private Long id;

    // 객체 대신 ID만 전달 (Flatting)
    private Long parentId;
    private Long nextNodeId;

    private String nodeType;
    private String responseMessage;
    private String buttonText;
    private String actionCode;
    private Integer displayOrder;
    private Boolean isActive;

    private List<ChatFlowsDto> root;


    public static ChatFlowsResponseDto from(ChatFlows entity) {
        return ChatFlowsResponseDto.builder()
                .id(entity.getId())
                .nodeType(entity.getNodeType().name()) // String 반환
                .responseMessage(entity.getResponseMessage())
                .buttonText(entity.getButtonText())
                .actionCode(entity.getActionCode())
                .build();
    }


}
