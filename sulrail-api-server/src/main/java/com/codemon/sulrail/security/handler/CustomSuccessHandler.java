package com.codemon.sulrail.security.handler;

import com.codemon.sulrail.feature.auth.domain.RefreshToken;
import com.codemon.sulrail.feature.auth.persistence.RefreshTokenRepository;
import com.codemon.sulrail.feature.auth.util.JwtService;
import com.codemon.sulrail.security.application.dto.CustomUserDetails;
import com.codemon.sulrail.infra.web.util.CookieManager;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomSuccessHandler implements AuthenticationSuccessHandler {
    private final JwtService jwtService;
    private final CookieManager cookieManager;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.access.header}")
    private String accessHeader;
    @Value("${jwt.refresh.header}")
    private String refreshHeader;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        CustomUserDetails userDetails = (CustomUserDetails) UserPrincipalUtil.getUserPrincipal()
                .orElseThrow(() -> new RuntimeException());

        String accessToken = jwtService.issueAccessToken(userDetails);
        String refreshToken = jwtService.issueRefreshToken(userDetails);
        refreshTokenRepository.save(new RefreshToken(refreshToken, userDetails.getId()));

        response.setStatus(HttpServletResponse.SC_OK);
        response.addHeader(HttpHeaders.SET_COOKIE, cookieManager.generate(accessHeader, accessToken).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, cookieManager.generate(refreshHeader, refreshToken).toString());

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter()
                .write("{\"success\": true, \"userId\": " + userDetails.getId() + "}");
        response.getWriter().flush();
        response.getWriter().close();
    }
}
