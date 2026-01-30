package com.example.demo.domain.chat.service;

import com.example.demo.domain.chat.dto.ChatFlowsResponseDto;
import com.example.demo.domain.chat.repository.ChatFlowsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatFlowsService {

    private final ChatFlowsRepository chatFlowsRepository;

    // 루트 메뉴 가져오기
    public List<ChatFlowsResponseDto> getRootMenu() {
        return chatFlowsRepository.findRootNodes().stream()
                .map(ChatFlowsResponseDto::from)
                .collect(Collectors.toList());
    }

    // 다음 단계 버튼들 가져오기
    public List<ChatFlowsResponseDto> getNextStep(Long currentId) {
        return chatFlowsRepository.findChildren(currentId).stream()
                .map(ChatFlowsResponseDto::from)
                .collect(Collectors.toList());
    }

}
