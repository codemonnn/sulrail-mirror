package com.codemon.sulrail.security.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public final class CookieManager {
    @Value("${domain}")
    private String domain;

    public ResponseCookie generate(String cookieName, String cookieValue) {
        return ResponseCookie.from(cookieName, cookieValue)
                .secure(true)
                .path("/")
                .httpOnly(false)
                .domain(domain)
                .build();
    }

    public ResponseCookie delete(String cookieName) {
        return ResponseCookie.from(cookieName)
                .secure(true)
                .path("/")
                .httpOnly(true)
                .domain(domain)
                .maxAge(0)
                .build();
    }

    public static String getCookieValue(String cookieName, HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }

        return Arrays.stream(request.getCookies())
                .filter(cookie -> cookieName.equals(cookie.getName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException())
                .getValue();
    }
}
