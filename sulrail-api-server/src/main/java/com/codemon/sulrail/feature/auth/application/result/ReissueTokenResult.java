package com.codemon.sulrail.feature.auth.application.result;

import org.springframework.http.ResponseCookie;

public record ReissueTokenResult(
        String accessToken,
        String refreshToken
) {
}
