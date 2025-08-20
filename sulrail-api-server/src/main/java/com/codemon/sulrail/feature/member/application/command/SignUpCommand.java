package com.codemon.sulrail.feature.member.application.command;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.MemberErrorCode;
import com.codemon.sulrail.feature.member.domain.Gender;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

public record SignUpCommand(
        String phone,
        String name,
        String nickname,
        Gender gender,
        LocalDate birthDate,
        String introduction,
        String mbti,
        MultipartFile profile,
        String key
) {
    public SignUpCommand {
        LocalDate today = LocalDate.now();
        LocalDate threshold = birthDate.plusYears(18);

        if (threshold.isAfter(today)) {
            throw new SulrailException(MemberErrorCode.BAD_REQUEST_MIN_AGE);
        }
    }
}
