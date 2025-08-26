package com.codemon.sulrail.chat.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

@RedisHash(value = "Subscription")
@Getter
@Setter
@AllArgsConstructor
public class StompSubscription {
    @Id
    private String sessionId;
    private String serverInstanceId;
    private Long memberId;
    private Long chatRoomId;
}
