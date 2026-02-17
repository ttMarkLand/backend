package com.example.demo.domain.chat.service;
import com.example.demo.base.enums.NodeType;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.chat.dto.admin.ChatFlowsAdminCreateRequest;
import com.example.demo.domain.chat.dto.admin.ChatFlowsAdminResponse;
import com.example.demo.domain.chat.dto.admin.ChatFlowsAdminUpdateRequest;
import com.example.demo.domain.chat.entity.ChatFlows;
import com.example.demo.domain.chat.repository.ChatFlowsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatFlowsAdminService {

    private final ChatFlowsRepository chatFlowsRepository;

    @Transactional(readOnly = true)
    public List<String> getNodeTypes() {
        return Arrays.stream(NodeType.values()).map(Enum::name).toList();
    }

    @Transactional(readOnly = true)
    public List<ChatFlowsAdminResponse> getRoot() {
        return chatFlowsRepository.findRootNodes()
                .stream().map(ChatFlowsAdminResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ChatFlowsAdminResponse> getChildren(Long parentId) {
        // parent 존재 검증
        requireNode(parentId);
        return chatFlowsRepository.findChildren(parentId)
                .stream().map(ChatFlowsAdminResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ChatFlowsAdminResponse getOne(Long id) {
        return ChatFlowsAdminResponse.from(requireNode(id));
    }

    @Transactional
    public ChatFlowsAdminResponse create(ChatFlowsAdminCreateRequest req) {
        ChatFlows parent = null;
        if (req.getParentId() != null) {
            parent = requireNode(req.getParentId());
        }

        NodeType nodeType = parseNodeType(req.getNodeType());

        // root면 buttonText=null 강제, child면 trim + 필수
        String buttonText = normalizeButtonText(parent, req.getButtonText());

        Integer displayOrder = normalizeDisplayOrder(req.getDisplayOrder());
        Boolean isActive = (req.getIsActive() != null) ? req.getIsActive() : true;

        ChatFlows node = ChatFlows.createForAdmin(
                parent,
                nodeType,
                req.getResponseMessage(),
                buttonText,
                req.getActionCode(),
                displayOrder,
                isActive
        );

        ChatFlows saved = chatFlowsRepository.save(node);
        return ChatFlowsAdminResponse.from(saved);
    }

    @Transactional
    public ChatFlowsAdminResponse update(Long id, ChatFlowsAdminUpdateRequest req) {
        ChatFlows node = requireNode(id);

        NodeType nodeType = parseNodeType(req.getNodeType());

        String buttonText;
        if (node.getParentId() == null) {
            buttonText = null;
        } else {
            if (req.getButtonText() == null || req.getButtonText().isBlank()) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR, "buttonText는 필수입니다.");
            }
            buttonText = req.getButtonText().trim();
        }

        Integer displayOrder = normalizeDisplayOrder(req.getDisplayOrder());
        Boolean isActive = (req.getIsActive() != null) ? req.getIsActive() : node.getIsActive();

        node.updateForAdmin(
                nodeType,
                req.getResponseMessage(),
                buttonText,
                req.getActionCode(),
                displayOrder,
                isActive
        );

        return ChatFlowsAdminResponse.from(node);
    }

    @Transactional
    public void delete(Long id) {
        ChatFlows node = requireNode(id);
        chatFlowsRepository.delete(node);
    }

    private ChatFlows requireNode(Long id) {
        return chatFlowsRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "chat_flows NOT_FOUND: " + id
                ));
    }

    private NodeType parseNodeType(String raw) {
        try {
            return NodeType.valueOf(raw);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "nodeType INVALID: " + raw);
        }
    }

    private String normalizeButtonText(ChatFlows parentOrNull, String raw) {
        // ✅ 최상단(root): 버튼 텍스트 없음(항상 null 유지)
        if (parentOrNull == null) return null;

        // ✅ child: 필수
        if (raw == null || raw.isBlank()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "buttonText는 필수입니다.");
        }
        return raw.trim();
    }

    private Integer normalizeDisplayOrder(Integer raw) {
        if (raw == null) return 0;
        if (raw < 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "displayOrder는 0 이상이어야 합니다.");
        }
        return raw;
    }
}
