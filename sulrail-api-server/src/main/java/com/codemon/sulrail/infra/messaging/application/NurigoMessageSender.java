package com.codemon.sulrail.infra.messaging.application;

import com.codemon.sulrail.auth.application.result.IssueCodeResult;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.nurigo.sdk.message.exception.NurigoEmptyResponseException;
import net.nurigo.sdk.message.exception.NurigoException;
import net.nurigo.sdk.message.exception.NurigoMessageNotReceivedException;
import net.nurigo.sdk.message.exception.NurigoUnknownException;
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
    public Boolean send(String to, String content) {
        Message message = new Message();
        message.setFrom(senderPhone);
        message.setTo(to);
        message.setText(content);

        try {
            messageService.send(message);
        } catch (Exception e) {
            log.error("메시지 전송 실패: from={} to={} message={} {}", senderPhone, to, e.getMessage(), e.getCause().toString());

            if (e instanceof NurigoException) {
                return false;
            }

            // TODO: 커스텀 예외 처리
            throw new RuntimeException();
        }

        return true;
    }
}
