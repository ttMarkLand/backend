package com.example.demo.domain.chat.dto.admin;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatFlowsAdminCreateRequest {

    // null이면 root 생성
    private Long parentId;

    @NotBlank(message = "nodeType은 필수입니다.")
    private String nodeType;

    @NotBlank(message = "responseMessage는 필수입니다.")
    private String responseMessage;

    // root(parentId=null)이면 null 허용, child면 필수(조건부)
    private String buttonText;

    private String actionCode;

    // 음수 방지
    @PositiveOrZero(message = "displayOrder는 0 이상이어야 합니다.")
    private Integer displayOrder;

    private Boolean isActive;

    // parentId가 있을 때만 buttonText 필수
    @AssertTrue(message = "parentId가 있을 때 buttonText는 필수입니다.")
    public boolean isButtonTextValid() {
        if (parentId == null) return true;
        return buttonText != null && !buttonText.isBlank();
    }
}
