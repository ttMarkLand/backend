package com.example.demo.domain.chat.repository;

import com.example.demo.domain.chat.entity.ChatFlows;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import java.util.List;

import static com.example.demo.domain.chat.entity.QChatFlows.chatFlows;


@RequiredArgsConstructor
public class ChatFlowsRepositoryImpl implements ChatFlowsRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    // 1. 루트 노드 조회 (parentId가 Null인 것)
    @Override
    public List<ChatFlows> findRootNodes() {
        return queryFactory
                .selectFrom(chatFlows)
                .where(chatFlows.parentId.isNull())
                .orderBy(chatFlows.displayOrder.asc())
                .fetch();
    }

    // 2. 자식 노드 조회 (특정 parentId를 가진 것)
    @Override
    public List<ChatFlows> findChildren(Long parentId) {
        return queryFactory
                .selectFrom(chatFlows)
                .where(chatFlows.parentId.id.eq(parentId)) // 조건: parentId == 전달받은 ID
                .orderBy(chatFlows.displayOrder.asc())
                .fetch();
    }
}
