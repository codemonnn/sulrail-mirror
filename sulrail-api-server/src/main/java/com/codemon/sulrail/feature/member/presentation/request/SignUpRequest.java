package com.codemon.sulrail.feature.member.presentation.request;

import com.codemon.sulrail.feature.member.application.command.SignUpCommand;
import com.codemon.sulrail.feature.member.domain.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

public record SignUpRequest(
        @Pattern(regexp = "^\\d{11}$", message = "전화번호는 숫자 11자리여야 합니다.")
        String phone,
        @NotBlank(message = "성함은 필수입니다.")
        String name,
        @NotBlank(message = "닉네임은 필수입니다.")
        String nickname,
        @NotNull(message = "성별은 필수입니다.")
        Gender gender,
        @NotNull(message = "생년월일은 필수입니다.")
        LocalDate birthDate,
        String introduction,
        String mbti,
        MultipartFile profile,
        @NotBlank(message = "멱등키는 필수입니다.")
        String key
) {
        public SignUpCommand toCommand() {
                return new SignUpCommand(
                        this.phone(),
                        this.name(),
                        this.nickname(),
                        this.gender(),
                        this.birthDate(),
                        this.introduction(),
                        this.mbti(),
                        this.profile(),
                        this.key()
                );
        }
}
