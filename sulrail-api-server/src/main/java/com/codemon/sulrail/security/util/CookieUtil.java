package com.codemon.sulrail.security.util;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public final class CookieUtil {
    private static final String origin = "i13d105.p.ssafy.io";

    public static ResponseCookie generate(String cookieName, String cookieValue) {
        return ResponseCookie.from(cookieName, cookieValue)
                .secure(true)
                .path("/")
                .httpOnly(true)
                .domain(origin)
                .build();
    }

    public static ResponseCookie delete(String cookieName) {
        return ResponseCookie.from(cookieName)
                .secure(true)
                .path("/")
                .httpOnly(true)
                .domain(origin)
                .maxAge(0)
                .build();
    }
}
