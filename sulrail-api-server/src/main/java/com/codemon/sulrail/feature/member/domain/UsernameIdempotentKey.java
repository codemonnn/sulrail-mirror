package com.codemon.sulrail.feature.member.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.io.Serializable;
import java.time.LocalDateTime;

@RedisHash(value = "UsernameIdempotentKey", timeToLive = 60 * 60)
@Getter
@Setter
public class UsernameIdempotentKey implements Serializable {
    @Id
    private String key;
    private String username;
    private LocalDateTime createdAt;

    public UsernameIdempotentKey() {
    }

    public UsernameIdempotentKey(String key, String username) {
        this.key = key;
        this.username = username;
        this.createdAt = LocalDateTime.now();
    }
}
