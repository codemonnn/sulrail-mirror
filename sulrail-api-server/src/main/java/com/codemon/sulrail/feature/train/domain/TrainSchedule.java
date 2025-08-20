package com.codemon.sulrail.feature.train.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

import java.io.Serializable;
import java.time.LocalDateTime;

@RedisHash(value = "TrainSchedule")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
public class TrainSchedule implements Serializable {
    @Id
    private String request;
    private String responseBodyString;
    private LocalDateTime createdAt;

    @TimeToLive
    private Long ttl;

    public TrainSchedule(String request, String responseBodyString, Long ttl) {
        this.request = request;
        this.responseBodyString = responseBodyString;
        this.createdAt = LocalDateTime.now();
        this.ttl = ttl != null ? ttl : 60 * 60 * 24;
    }
}
