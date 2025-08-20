package com.codemon.sulrail.feature.auth.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

@RedisHash(value = "BlackAccessToken", timeToLive = 60 * 5)
@Getter
@Setter
@AllArgsConstructor
public class BlackAccessToken {
    @Id
    private String token;
    private Long userId;
}
