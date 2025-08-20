package com.codemon.sulrail.feature.chat.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

@RedisHash(value = "Subscription")
@Getter
@Setter
@AllArgsConstructor
public class Subscription {
    @Id
    private String subscriptionId;
    private Long memberId;
    private Long chatRoomId;
}
