package com.example.demo.domain.chat.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatFlowsAdminUpdateRequest {

    @NotBlank(message = "nodeType은 필수입니다.")
    private String nodeType;

    @NotBlank(message = "responseMessage는 필수입니다.")
    private String responseMessage;

    // root 노드는 null이어야 하므로 NotBlank 제거
    private String buttonText;

    private String actionCode;

    // 음수 방지
    @PositiveOrZero(message = "displayOrder는 0 이상이어야 합니다.")
    private Integer displayOrder;

    private Boolean isActive;
}
