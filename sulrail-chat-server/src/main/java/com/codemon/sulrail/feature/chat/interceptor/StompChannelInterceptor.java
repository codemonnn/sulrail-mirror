package com.codemon.sulrail.feature.chat.interceptor;//package com.codemon.sulrail.infra.web.interceptor;

import com.codemon.sulrail.feature.auth.persistence.BlackAccessTokenRepository;
import com.codemon.sulrail.feature.auth.util.JwtService;
import com.codemon.sulrail.feature.chat.application.ChatService;
import com.codemon.sulrail.feature.chat.application.ChatStreamService;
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
public class StompChannelInterceptor implements ChannelInterceptor {
    private final JwtService jwtService;
    private final ChatService chatService;
    private final ChatStreamService chatStreamService;
    private final BlackAccessTokenRepository blackAccessTokenRepository;

    @Value("${jwt.access.header}")
    private String HEADER;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        log.info("STOMP Message: {}", message);

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor.getCommand() == null) {
            return message;
        }

        if (accessor.getCommand().equals(StompCommand.CONNECT)) {
            verifyJwtToken(accessor);
            return message;
        }

        if (accessor.getCommand().equals(StompCommand.SUBSCRIBE)) {
            if (accessor.getUser() == null) {
                return message;
            }

            String subscriptionId = accessor.getSubscriptionId();
            Long memberId = Long.parseLong(accessor.getUser().getName());
            Long roomId = parseChatRoomId(accessor.getDestination());

            Boolean success = chatService.subscribe(subscriptionId, memberId, roomId);
            if (success) {
                chatStreamService.subscribe(roomId);
            }

            log.info("STOMP 구독 실패");

            return success ? message : null;
        }

        if (accessor.getCommand().equals(StompCommand.UNSUBSCRIBE)) {
            String subscriptionId = accessor.getSubscriptionId();

            chatService.visit(subscriptionId);

            log.info("STOMP 구독 해제");

            return message;
        }

        return message;
    }

    private void verifyJwtToken(StompHeaderAccessor accessor) {
        String accessToken = accessor.getFirstNativeHeader(HEADER);
        JwtStatus jwtStatus = jwtService.checkToken(accessToken, JwtType.ACCESS);
        if (jwtStatus != JwtStatus.VALID || existInBlackList(accessToken)) {
            throw new RuntimeException();
        }

        setAuthentication(accessToken, accessor);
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

    private Long parseChatRoomId(String destination) {
        if (destination == null || !destination.startsWith("/subscriber/chat.")) {
            return null;
        }

        try {
            String idStr = destination.substring("/subscriber/chat.".length());

            return Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            log.error("잘못된 방 ID: {}", destination);
            return null;
        }
    }
}
