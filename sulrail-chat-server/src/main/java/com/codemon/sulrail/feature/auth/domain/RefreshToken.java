package com.codemon.sulrail.feature.auth.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

@RedisHash(value = "RefreshToken", timeToLive = 60 * 60 * 24 * 14)
@Getter
@Setter
@AllArgsConstructor
public class RefreshToken {
    @Id
    private String token;
    private Long userId;
}
