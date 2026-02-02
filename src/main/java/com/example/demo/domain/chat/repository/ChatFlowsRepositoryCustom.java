package com.example.demo.domain.chat.repository;

import com.example.demo.domain.chat.entity.ChatFlows;

import java.util.List;

public interface ChatFlowsRepositoryCustom {

    // 1. 루트 노드 조회 (parentId가 Null인 것)
    List<ChatFlows> findRootNodes();

    // 2. 자식 노드 조회 (특정 parentId를 가진 것)
    List<ChatFlows> findChildren(Long parentId);

}
