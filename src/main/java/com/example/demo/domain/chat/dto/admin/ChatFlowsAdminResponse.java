package com.example.demo.domain.chat.dto.admin;

import com.example.demo.domain.chat.entity.ChatFlows;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatFlowsAdminResponse {

    private Long id;
    private Long parentId;

    private String nodeType;
    private String responseMessage;
    private String buttonText;
    private String actionCode;

    private Integer displayOrder;
    private Boolean isActive;

    public static ChatFlowsAdminResponse from(ChatFlows e) {
        return ChatFlowsAdminResponse.builder()
                .id(e.getId())
                .parentId(e.getParentId() != null ? e.getParentId().getId() : null)
                .nodeType(e.getNodeType() != null ? e.getNodeType().name() : null)
                .responseMessage(e.getResponseMessage())
                .buttonText(e.getButtonText())
                .actionCode(e.getActionCode())
                .displayOrder(e.getDisplayOrder())
                .isActive(e.getIsActive())
                .build();
    }
}