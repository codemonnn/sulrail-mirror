package com.codemon.sulrail.feature.notification.application;

import com.codemon.sulrail.feature.notification.domain.FcmToken;
import com.codemon.sulrail.feature.notification.domain.NotificationType;
import com.codemon.sulrail.feature.notification.persistance.FcmTokenRepository;
import com.codemon.sulrail.infra.firebase.application.FirebaseMessageSender;
import com.codemon.sulrail.infra.firebase.application.dto.SendMessageCommand;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class NotificationScheduler {
    private final FirebaseMessageSender firebaseMessageSender;
    private final FcmTokenRepository fcmTokenRepository;

//    @Scheduled(cron = "*/10 * * * * *") // 테스트용
    @Scheduled(cron = "0 0 21 * * *")
    public void sendRemindNotification() {
        LocalDate scheduleStartDate = LocalDate.now().plusDays(1);
        List<FcmToken> tokens = fcmTokenRepository.findAllByScheduleStartAtAndIsDeletedFalse(scheduleStartDate);
        tokens = filterToken(tokens);

        if (tokens.isEmpty()) {
            log.info("내일 여행을 떠나는 사용자가 없어 알림을 보내지 않았습니다");
            return;
        }

        SendMessageCommand command = SendMessageCommand.of(tokens, NotificationType.REMIND);

        Integer result = firebaseMessageSender.sendAll(command);

        log.info("{}개의 여행 리마인드 알림을 보냈습니다", result);
    }

//    @Scheduled(cron = "*/10 * * * * *") // 테스트용
    @Scheduled(cron = "0 0 21 * * *")
    public void sendBookingTrainNotification() {
        LocalDate passEndDate = LocalDate.now().plusDays(14);
        List<FcmToken> tokens = fcmTokenRepository.findAllByScheduleEndAtAndIsDeletedFalse(passEndDate);
        tokens = filterToken(tokens);

        if (tokens.isEmpty()) {
            log.info("내일로 패스를 구매할 사용자가 없어 알림을 보내지 않았습니다");
            return;
        }

        SendMessageCommand command = SendMessageCommand.of(tokens, NotificationType.BOOK_TRAIN);

        Integer result = firebaseMessageSender.sendAll(command);

        log.info("{}개의 내일로 패스 예매 알림을 보냈습니다", result);
    }

    private List<FcmToken> filterToken(List<FcmToken> tokens) {
        Set<String> distinctToken = new HashSet<>();

        return tokens.stream()
                .filter(fcm -> {
                    if (distinctToken.contains(fcm.getToken())) {
                        return false;
                    }
                    distinctToken.add(fcm.getToken());
                    return true;
                })
                .toList();
    }
}
