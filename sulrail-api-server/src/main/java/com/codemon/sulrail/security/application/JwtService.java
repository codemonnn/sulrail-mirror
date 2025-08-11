package com.codemon.sulrail.security.application;

import com.codemon.sulrail.security.application.dto.CustomUserDetails;
import com.codemon.sulrail.security.application.dto.JwtStatus;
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
    private final Long accessTokenExpiredTime;
    private final Long refreshTokenExpiredTime;

    public JwtService(@Value("${jwt.access.secret}") String accessSecret,
                      @Value("${jwt.refresh.secret}") String refreshSecret,
                      @Value("${jwt.access.expire}") Long accessTokenExpiredTime,
                      @Value("${jwt.refresh.expire}") Long refreshTokenExpiredTime) {
        this.accessSecret = createSecretKey(accessSecret);
        this.refreshSecret = createSecretKey(refreshSecret);
        this.accessTokenExpiredTime = accessTokenExpiredTime;
        this.refreshTokenExpiredTime = refreshTokenExpiredTime;
    }

    public String issueAccessToken(CustomUserDetails userDetails) {
        long time = System.currentTimeMillis();

        return Jwts.builder()
                .claim("id", userDetails.getId())
                .claim("role", userDetails.getRole())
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

    public JwtStatus checkAccessToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(accessSecret)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getExpiration();
        } catch (ExpiredJwtException e) {
            return JwtStatus.EXPIRED;
        } catch (JwtException | IllegalArgumentException e) {
            return JwtStatus.INVALID;
        }

        return JwtStatus.VALID;
    }

    public JwtStatus checkRefreshToken(String refreshToken) {
        try {
            Jwts.parser()
                    .verifyWith(refreshSecret)
                    .build()
                    .parseSignedClaims(refreshToken)
                    .getPayload()
                    .getExpiration();
        } catch (ExpiredJwtException e) {
            return JwtStatus.EXPIRED;
        } catch (JwtException | IllegalArgumentException e) {
            return JwtStatus.INVALID;
        }

        return JwtStatus.VALID;
    }

    public Long getIdFromAccessToken(String token) {
        return Jwts.parser()
                .verifyWith(accessSecret)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("id", Long.class);
    }

    public String getRoleFromAccessToken(String token) {
        return Jwts.parser()
                .verifyWith(accessSecret)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role", String.class);
    }

    public Long getIdFromRefreshToken(String token) {
        return Jwts.parser()
                .verifyWith(refreshSecret)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("id", Long.class);
    }

    private SecretKey createSecretKey(String secret) {
        return new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8),
                Jwts.SIG.HS256.key().build().getAlgorithm()
        );
    }
}
