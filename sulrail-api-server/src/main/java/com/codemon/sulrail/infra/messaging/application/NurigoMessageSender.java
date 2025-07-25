package com.codemon.sulrail.infra.messaging.application;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.nurigo.sdk.message.model.Message;
import net.nurigo.sdk.message.service.DefaultMessageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class NurigoMessageSender implements MessageSender {
    private final DefaultMessageService messageService;

    @Value("${message.sender}")
    private String senderPhone;

    @Override
    public void send(String to, String content) {
        Message message = new Message();
        message.setFrom(senderPhone);
        message.setTo(to);
        message.setText(content);

        try {
            messageService.send(message);
        } catch (Exception e) {
            log.error("인증코드 메시지 전송 실패: receiver={} {}", to, e.getCause().toString());
            // TODO: 커스텀 예외 처리
            throw new RuntimeException();
        }
    }
}
