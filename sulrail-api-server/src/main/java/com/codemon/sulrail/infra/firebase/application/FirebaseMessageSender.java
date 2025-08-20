package com.codemon.sulrail.infra.firebase.application;

import com.codemon.sulrail.infra.firebase.application.dto.SendMessageCommand;
import com.codemon.sulrail.feature.notification.domain.NotificationType;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.google.firebase.messaging.SendResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class FirebaseMessageSender {
    private final FirebaseMessaging firebaseMessaging;

    public int sendAll(SendMessageCommand command) {
        List<Message> messages = toMessages(command.tokens(), command.notificationType(), command.data());

        try {
            BatchResponse batchResponse = firebaseMessaging.sendEach(messages);

            for (SendResponse response : batchResponse.getResponses()) {
                if (!response.isSuccessful()) {
                    log.error("Firebase 메시지 전송 실패: ", response.getException());
                }
            }

            return batchResponse.getSuccessCount();
        } catch (FirebaseMessagingException e) {
            log.error("Firebase 메시지 전송 실패: ", e);
        }

        return 0;
    }

    public static List<Message> toMessages(List<SendMessageCommand.Token> tokens, NotificationType type, Map<String, String> data) {
        Notification notification = Notification.builder()
                .setTitle(type.getTitle() != null ? type.getTitle() : data.get("notiTitle").toString())
                .setBody(type.getBody() != null ? type.getBody() : data.get("notiBody").toString())
                .build();

        return tokens.stream()
                .map(token -> {
                    Message.Builder builder = Message.builder()
                            .setToken(token.token())
                            .setNotification(notification);

                    if (data == null) {
                        return builder.build();
                    }

                    Iterator<Map.Entry<String, String>> iterator = data.entrySet().iterator();
                    while (iterator.hasNext()) {
                        Map.Entry<String, String> item = iterator.next();
                        if (item.getKey().startsWith("noti")) {
                            continue;
                        }

                        builder.putData(item.getKey(), item.getValue());
                    }

                    return builder.build();
                })
                .toList();
    }
}
