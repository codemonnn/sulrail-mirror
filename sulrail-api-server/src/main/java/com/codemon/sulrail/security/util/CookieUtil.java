package com.codemon.sulrail.security.util;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public final class CookieUtil {
    @Value("${domain}")
    private String domain;

    public static ResponseCookie generate(String cookieName, String cookieValue) {
        return ResponseCookie.from(cookieName, cookieValue)
                .secure(true)
                .path("/")
                .httpOnly(true)
                .domain(domain)
                .build();
    }

    public static ResponseCookie delete(String cookieName) {
        return ResponseCookie.from(cookieName)
                .secure(true)
                .path("/")
                .httpOnly(true)
                .domain(domain)
                .maxAge(0)
                .build();
    }
}
