package com.codemon.sulrail.infra.web.interceptor;

import com.codemon.sulrail.security.application.JwtService;
import com.codemon.sulrail.security.config.CustomAuthenticationToken;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class JwtChannelInterceptor implements ChannelInterceptor {
    private final JwtService jwtService;

    @Value("${jwt.access.header}")
    private String HEADER;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (!accessor.getCommand().equals(StompCommand.CONNECT)) {
            return message;
        }

        String accessToken = accessor.getFirstNativeHeader(HEADER);
        if (jwtService.isInvalidAccessToken(accessToken)) {
            throw new RuntimeException();
        }

        setAuthentication(accessToken, accessor);

        return message;
    }

    private void setAuthentication(String accessToken, StompHeaderAccessor accessor) {
        Long id = jwtService.getIdFromAccessToken(accessToken);
        String nickname = jwtService.getNicknameFromAccessToken(accessToken);
        List<GrantedAuthority> role = List.of(
                new SimpleGrantedAuthority(jwtService.getRoleFromAccessToken(accessToken))
        );

        Authentication authentication = new CustomAuthenticationToken(id, nickname, role);

        accessor.setUser(authentication);
    }
}
