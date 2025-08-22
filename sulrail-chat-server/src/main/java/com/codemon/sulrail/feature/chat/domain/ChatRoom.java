package com.codemon.sulrail.feature.chat.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.time.LocalDateTime;

@RedisHash(value = "ChatRoom")
@Getter
@Setter
public class ChatRoom {
    @Id
    private Long id;

    private String lastContent;

    private LocalDateTime lastSentAt;

    public ChatRoom(Long id) {
        this.id = id;
    }

    public void receiveLastMessage(String lastContent, LocalDateTime lastSentAt) {
        this.lastContent = lastContent;
        this.lastSentAt = lastSentAt;
    }
}
