package com.codemon.sulrail.infra.firebase.application.dto;

import com.codemon.sulrail.notification.domain.FcmToken;
import com.codemon.sulrail.notification.domain.NotificationType;

import java.util.List;

public record SendMessageCommand(
    List<Token> tokens,
    NotificationType notificationType,
    String data
) {
    public static SendMessageCommand of(List<FcmToken> tokens, NotificationType notificationType) {
        return new SendMessageCommand(
                tokens.stream().map(Token::from).toList(),
                notificationType,
                null
        );
    }

    public static SendMessageCommand of(List<FcmToken> tokens, NotificationType notificationType, String data) {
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
