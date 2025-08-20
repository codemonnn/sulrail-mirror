package com.codemon.sulrail.feature.notification.application;

import com.codemon.sulrail.feature.notification.domain.FcmToken;
import com.codemon.sulrail.feature.notification.domain.NotificationType;
import com.codemon.sulrail.feature.notification.persistance.FcmTokenRepository;
import com.codemon.sulrail.infra.firebase.application.FirebaseMessageSender;
import com.codemon.sulrail.infra.firebase.application.dto.SendMessageCommand;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class NotificationSender {
    private final FirebaseMessageSender firebaseMessageSender;
    private final FcmTokenRepository fcmTokenRepository;

    public void sendChatMessageNotification(Long roomId, Long senderId, String content, Set<Long> subscriber) {
        List<FcmToken> tokens = fcmTokenRepository.findAllByChatRoom(roomId);

        Set<String> distinctToken = new HashSet<>();
        List<FcmToken> receivers = new ArrayList<>();
        String senderNickname = "알 수 없음";
        for (FcmToken fcmToken : tokens) {
            if (fcmToken.getMember().getId().equals(senderId)) {
                senderNickname = fcmToken.getMember().getNickname();
                continue;
            }

            if (subscriber.contains(fcmToken.getMember().getId())) {
                continue;
            }

            if (distinctToken.contains(fcmToken.getToken())) {
                continue;
            }

            receivers.add(fcmToken);
            distinctToken.add(fcmToken.getToken());
        }

        if (receivers.isEmpty()) {
            log.info("채팅방에 알림을 수신할 사용자가 없어 알림을 보내지 않았습니다");
            return;
        }

        Map<String, String> data = new HashMap<>();
        data.put("notiTitle", senderNickname);
        data.put("notiBody", content);
        data.put("type", "MESSAGE");
        data.put("roomId", roomId.toString());
        data.put("content", content);

        SendMessageCommand command = SendMessageCommand.of(receivers, NotificationType.CHAT_DATA, data);

        Integer result = firebaseMessageSender.sendAll(command);
        log.info("{}개의 채팅 알림을 보냈습니다", result);
    }
}
