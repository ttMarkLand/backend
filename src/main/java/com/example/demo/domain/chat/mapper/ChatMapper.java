package com.example.demo.domain.chat.mapper;

import com.example.demo.domain.chat.dto.*;
import com.example.demo.domain.chat.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatMapper {
    ChatSessionDto toSessionDto(ChatSession entity);
    ChatSession toEntity(ChatSessionDto chatSessionDto);

    ChatAttachmentDto toChatAttachmentDto(ChatAttachment entity);
    ChatAttachment toEntity(ChatAttachmentDto chatAttachmentDto);

    ChatMessageDto toChatMessageDto(ChatMessage entity);
    ChatMessage toEntity(ChatMessageDto chatMessageDto);

    ChatReadStateDto toChatReadStateDto(ChatReadState entity);
    ChatReadState toEntity(ChatReadStateDto chatReadStateDto);

    // 1. 단일 변환 시 객체에서 ID를 추출하도록 명시
    @Mapping(source = "parent.id", target = "parentId")
    @Mapping(source = "nextNode.id", target = "nextNodeId")
    ChatFlowsDto toDto(ChatFlows entity);

    // 2. 전체 트리 구조를 한 번에 보낼 때 사용
    List<ChatFlowsDto> toDtoList(List<ChatFlows> entities);

}
