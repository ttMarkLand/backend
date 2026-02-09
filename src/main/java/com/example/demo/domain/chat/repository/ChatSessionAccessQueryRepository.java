package com.example.demo.domain.chat.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.example.demo.domain.chat.dto.ChatSessionAccessView;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ChatSessionAccessQueryRepository {
    /* 단순히 존재 유무를 따지기 때문에 QueryDsl 안쓰고 Spring JPA Data로 짠 것.
    이게 QueryDsl보다 비교적 가볍고 동적쿼리가 아니기 때문에 QuesryDsl 필요성을 못느낌. */

    private final NamedParameterJdbcTemplate jdbc;
    private final JdbcTemplate jdbcTemplate;

    // 공통 검증로직 분리
    private boolean exists(String sql, Map<String, Object> params) {
        Integer count = jdbc.queryForObject(sql, params, Integer.class);
        return count != null && count > 0;
    }

    // 학생이 소유하고 있는 방인지
    public boolean isStudentRoom(Long roomId, Long studentId) {
        String sql = """
            SELECT count(1) FROM chat_session WHERE id = :roomId AND user_id = :studentId
            """;
        return exists(sql, Map.of("roomId", roomId, "studentId", studentId));
    }

    // 상담사가 참가(구독)한 방인지
    public boolean isCounselorAssignedRoom(Long roomId, Long counselorId){
        String sql = """
            SELECT count(1) FROM chat_session WHERE id = :roomId AND counselor_id = :counselorId
            """;
        return exists(sql, Map.of("roomId", roomId, "counselorId", counselorId));
    }

    // 상담사가 수락하여 현재 진행 중인 방인지
    public boolean isCounselorActiveRoom(Long roomId, Long counselorId) {
        String sql = """
            SELECT count(1)
            FROM chat_session
            WHERE id = :roomId
              AND counselor_id = :counselorId
              AND status = 'ACTIVE'
            """;
        return exists(sql, Map.of("roomId", roomId, "counselorId", counselorId));
    }

    // 채팅방 상태가 "ACTIVE"인 채팅방인지
    public boolean isRoomActive(Long roomId) {
        String sql = """
            SELECT count(1) FROM chat_session WHERE id = :roomId AND status = 'ACTIVE'
            """;
        return exists(sql, Map.of("roomId", roomId));
    }

    public Optional<ChatSessionAccessView> findById(Long roomId) {
        String sql = """
            SELECT
              id,
              user_id,
              counselor_id,
              status,
              started_at,
              ended_at
            FROM chat_session
            WHERE id = ?
        """;

        return jdbcTemplate.query(sql, rs -> {
            if (!rs.next()) return Optional.empty();

            Long id = rs.getLong("id");
            Long userId = rs.getLong("user_id");
            Long counselorId = rs.getObject("counselor_id") == null ? null : rs.getLong("counselor_id");
            String status = rs.getString("status");

            Timestamp startedTs = rs.getTimestamp("started_at");
            LocalDateTime startedAt = startedTs == null ? null : startedTs.toLocalDateTime();

            Timestamp endedTs = rs.getTimestamp("ended_at");
            LocalDateTime endedAt = endedTs == null ? null : endedTs.toLocalDateTime();

            return Optional.of(new ChatSessionAccessView(id, userId, counselorId, status, startedAt, endedAt));
        }, roomId);
    }
}
