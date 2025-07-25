package com.codemon.sulrail.auth.application;

import com.codemon.sulrail.auth.application.result.IssueCodeResult;
import com.codemon.sulrail.auth.domain.VerificationCode;
import com.codemon.sulrail.auth.persistence.VerificationCodeRepository;
import com.codemon.sulrail.auth.util.CodeGenerator;
import com.codemon.sulrail.infra.messaging.application.MessageSender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Transactional
@Slf4j
public class AuthService {
    private final CodeGenerator codeGenerator;
    private final MessageSender messageSender;
    private final VerificationCodeRepository verificationCodeRepository;

    public IssueCodeResult issueVerificationCode(String receiverPhone) {
        String code = codeGenerator.generate();
        String content = String.format("설레일 인증코드 [%s]\n타인에게 절대 알리지 마세요.", code);

        Boolean succeed = messageSender.send(receiverPhone, content);

        if (!succeed) {
            return new IssueCodeResult(false);
        }

        VerificationCode verificationCode = new VerificationCode(receiverPhone, code);
        verificationCodeRepository.save(verificationCode);

        return new IssueCodeResult(true);

    }
}
