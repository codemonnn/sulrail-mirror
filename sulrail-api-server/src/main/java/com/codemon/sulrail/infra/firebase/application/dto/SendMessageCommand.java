package com.codemon.sulrail.infra.firebase.application.dto;

import com.codemon.sulrail.feature.notification.domain.FcmToken;
import com.codemon.sulrail.feature.notification.domain.NotificationType;

import java.util.List;
import java.util.Map;

public record SendMessageCommand(
    List<Token> tokens,
    NotificationType notificationType,
    Map<String, String> data
) {
    public static SendMessageCommand of(List<FcmToken> tokens, NotificationType notificationType) {
        return new SendMessageCommand(
                tokens.stream().map(Token::from).toList(),
                notificationType,
                null
        );
    }

    public static SendMessageCommand of(List<FcmToken> tokens, NotificationType notificationType, Map<String, String> data) {
        return new SendMessageCommand(
                tokens.stream().map(Token::from).toList(),
                notificationType,
                data
        );
    }

    public record Token(
            String token,
            Long memberId
    ) {
        public static Token from(FcmToken fcmToken) {
            return new Token(fcmToken.getToken(), fcmToken.getMember().getId());
        }
    }
}
