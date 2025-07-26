package com.codemon.sulrail.auth.domain;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;

import java.io.Serializable;

@RedisHash("VerificationCode")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class VerifiedMember implements Serializable {
    @Id
    private String phone;
    private String username;
    private String password;
}
