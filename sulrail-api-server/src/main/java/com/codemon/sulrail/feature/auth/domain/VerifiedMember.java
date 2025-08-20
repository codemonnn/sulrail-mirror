package com.codemon.sulrail.feature.auth.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.io.Serializable;

@RedisHash("VerifiedMember")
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
