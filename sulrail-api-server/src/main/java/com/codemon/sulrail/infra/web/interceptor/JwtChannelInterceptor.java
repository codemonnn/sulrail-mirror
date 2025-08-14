package com.codemon.sulrail.infra.web.interceptor;

import com.codemon.sulrail.auth.persistence.BlackAccessTokenRepository;
import com.codemon.sulrail.security.application.JwtService;
import com.codemon.sulrail.security.application.dto.JwtStatus;
import com.codemon.sulrail.security.application.dto.JwtType;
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
    private final BlackAccessTokenRepository blackAccessTokenRepository;

    @Value("${jwt.access.header}")
    private String HEADER;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        log.info("STOMP Message: {}", message);

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor.getCommand() == null || !accessor.getCommand().equals(StompCommand.CONNECT)) {
            return message;
        }

        String accessToken = accessor.getFirstNativeHeader(HEADER);
        JwtStatus jwtStatus = jwtService.checkToken(accessToken, JwtType.ACCESS);
        if (jwtStatus != JwtStatus.VALID || existInBlackList(accessToken)) {
            throw new RuntimeException();
        }

        setAuthentication(accessToken, accessor);

        return message;
    }

    private void setAuthentication(String accessToken, StompHeaderAccessor accessor) {
        Long id = jwtService.getIdFromToken(accessToken, JwtType.ACCESS);
        List<GrantedAuthority> role = List.of(
                new SimpleGrantedAuthority(jwtService.getRoleFromToken(accessToken, JwtType.ACCESS))
        );

        Authentication authentication = new CustomAuthenticationToken(id, role);

        accessor.setUser(authentication);
    }

    private boolean existInBlackList(String accessToken) {
        return blackAccessTokenRepository.existsById(accessToken);
    }
}
