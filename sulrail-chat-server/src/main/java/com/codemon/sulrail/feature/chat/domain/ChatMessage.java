package com.codemon.sulrail.feature.chat.domain;

import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "chat_message")
@NoArgsConstructor
@Getter
public class ChatMessage {
    @Id
    private String id;

    private Long senderId;

    private Long chatRoomId;

    private String content;

    private LocalDateTime sentAt;

    private Long sequence;

    private MessageType type;

    @Builder
    public ChatMessage(Long senderId, Long chatRoomId, String content, LocalDateTime sentAt, Long sequence, MessageType type) {
        this.senderId = senderId;
        this.chatRoomId = chatRoomId;
        this.content = content;
        this.sentAt = sentAt;
        this.sequence = sequence;
        this.type = type;
    }
}