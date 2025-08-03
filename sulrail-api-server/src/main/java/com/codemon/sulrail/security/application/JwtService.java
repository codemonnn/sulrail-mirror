package com.codemon.sulrail.security.application;

import com.codemon.sulrail.security.application.dto.CustomUserDetails;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.sql.Date;

@Service
public class JwtService {
    private final SecretKey accessSecret;
    private final SecretKey refreshSecret;
    @Value("${jwt.access.expire}")
    private Long accessTokenExpiredTime;
    @Value("${jwt.refresh.expire}")
    private Long refreshTokenExpiredTime;

    public JwtService(@Value("${jwt.access.secret}") String accessSecret,
                      @Value("${jwt.refresh.secret}") String refreshSecret) {
        this.accessSecret = createSecretKey(accessSecret);
        this.refreshSecret = createSecretKey(refreshSecret);
    }

    public String issueAccessToken(CustomUserDetails userDetails) {
        long time = System.currentTimeMillis();

        return Jwts.builder()
                .claim("id", userDetails.getId())
                .claim("role", userDetails.getRole())
                .claim("nickname", userDetails.getNickname())
                .issuedAt(new Date(time))
                .expiration(new Date(time + accessTokenExpiredTime))
                .signWith(accessSecret)
                .compact();
    }

    public String issueRefreshToken(CustomUserDetails userDetails)  {
        long time = System.currentTimeMillis();

        return Jwts.builder()
                .claim("id", userDetails.getId())
                .claim("role", userDetails.getRole())
                .issuedAt(new Date(time))
                .expiration(new Date(time + refreshTokenExpiredTime))
                .signWith(refreshSecret)
                .compact();
    }

    public boolean isInvalidAccessToken(String accessToken) {
        return isExpiredAccessToken(accessToken);
    }

    private boolean isExpiredAccessToken(String token) {
        // TODO: 커스텀 예외 추가
        try {
            Jwts.parser()
                    .verifyWith(accessSecret)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getExpiration();
        } catch (ExpiredJwtException e) {
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            throw new RuntimeException();
        }

        return false;
    }

    public Long getIdFromAccessToken(String token) {
        return Jwts.parser()
                .verifyWith(accessSecret)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("id", Long.class);
    }

    public String getNicknameFromAccessToken(String token) {
        return Jwts.parser()
                .verifyWith(accessSecret)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("nickname", String.class);
    }

    public String getRoleFromAccessToken(String token) {
        return Jwts.parser()
                .verifyWith(accessSecret)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role", String.class);
    }
    private SecretKey createSecretKey(String secret) {
        return new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8),
                Jwts.SIG.HS256.key().build().getAlgorithm()
        );
    }
}
