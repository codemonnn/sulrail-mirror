package com.codemon.sulrail.security.filter;

import com.codemon.sulrail.security.application.JwtService;
import com.codemon.sulrail.security.application.dto.JwtStatus;
import com.codemon.sulrail.security.config.CustomAuthenticationToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Value("${jwt.access.header}")
    private String accessHeader;

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // Access token이 없으면 다음 필터로 넘김
        if (hasNoAccessCookie(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Access token 검증 & 유효하지 않은 토큰이면 다음으로 넘김
        String accessToken = getAccessToken(request);
        JwtStatus jwtStatus = jwtService.checkAccessToken(accessToken);
        if (jwtStatus != JwtStatus.VALID) {
            String jsonBody = String.format(
                    "{\"success\": false,\n\"code\": \"%s\",\n\"message\": \"%s\"}",
                    jwtStatus.getErrorCode().getCode(),
                    jwtStatus.getErrorCode().getMessage());

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(jsonBody);
            return;
        }

        // SecurityContextHolder에 Authentication 객체 등록
        setAuthentication(accessToken);

        filterChain.doFilter(request, response);
    }

    private boolean hasNoAccessCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return true;
        }

        return Arrays.stream(request.getCookies())
                .noneMatch(cookie -> accessHeader.equals(cookie.getName()));
    }

    private String getAccessToken(HttpServletRequest request) {
        return Arrays.stream(request.getCookies())
                .filter(cookie -> accessHeader.equals(cookie.getName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException())
                .getValue();
    }

    private void setAuthentication(String accessToken) {
        Long id = jwtService.getIdFromAccessToken(accessToken);
        List<GrantedAuthority> role = List.of(
                new SimpleGrantedAuthority(jwtService.getRoleFromAccessToken(accessToken))
        );

        Authentication authentication = new CustomAuthenticationToken(id, role);

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}