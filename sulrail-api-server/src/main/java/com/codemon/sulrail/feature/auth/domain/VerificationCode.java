package com.codemon.sulrail.feature.auth.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.io.Serializable;
import java.time.LocalDateTime;

@RedisHash(value = "VerificationCode", timeToLive = 60 * 5)
@Getter
@Setter
public class VerificationCode implements Serializable {
    @Id
    private String phone;
    private String code;
    private LocalDateTime createdAt;

    public VerificationCode() {
    }

    public VerificationCode(String phone, String code) {
        this.phone = phone;
        this.code = code;
        this.createdAt = LocalDateTime.now();
    }
}
