package com.example.demo.domain.chat.repository;

import com.example.demo.domain.chat.entity.ChatSession;
import com.example.demo.domain.chat.dto.ChatSessionAccessView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    @Query("""
        select new com.example.demo.domain.chat.dto.ChatSessionAccessView(
            s.id,
            s.userId,
            s.counselorId,
            s.status,
            s.startedAt,
            s.endedAt
        )
        from ChatSession s
        where s.id = :id
    """)
    Optional<ChatSessionAccessView> findAccessViewById(@Param("id") Long id);

    List<ChatSession> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("""
        select s
        from ChatSession s
        where (s.status = 'WAITING' and s.counselorId is null)
           or (s.counselorId = :counselorId and s.endedAt is null)
        order by s.createdAt desc
    """)
    List<ChatSession> findCounselorInbox(@Param("counselorId") Long counselorId);

    @Query("select s.userId from ChatSession s where s.id = :sessionId")
    Optional<Long> findUserIdBySessionId(@Param("sessionId") Long sessionId);
}
