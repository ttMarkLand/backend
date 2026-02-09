package com.example.demo.domain.chat.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "chat_read_state")
public class ChatReadState {

    @Id
    private String id; // roomId_userId 형태 추천

    @Indexed
    private Long roomId;

    @Indexed
    private Long userId;

    private Instant lastReadAt;
    private Instant updatedAt;

    public static String makeId(Long roomId, Long userId) {
        return roomId + "_" + userId;
    }
}
