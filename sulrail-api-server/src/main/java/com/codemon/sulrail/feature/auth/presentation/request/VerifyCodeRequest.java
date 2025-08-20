package com.codemon.sulrail.feature.auth.presentation.request;

import com.codemon.sulrail.feature.auth.application.command.VerifyCodeCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerifyCodeRequest(
        @NotBlank(message = "전화번호는 필수입니다")
        @Pattern(regexp = "^\\d{11}$", message = "전화번호는 숫자 11자리여야 합니다")
        String phone,
        @NotBlank(message = "유저네임은 필수입니다")
        String username,
        @NotBlank(message = "비밀번호는 필수입니다")
        @Pattern(regexp = "^[a-zA-Z0-9~!@#$%^&*()_+]{8,20}$", message = "비밀번호는 숫자와 영대소문자, 일부 특수문자로 이루어진 8-20자여야 합니다")
        String password,
        @NotBlank(message = "인증코드는 필수입니다")
        String code
) {
        public VerifyCodeCommand toCommand() {
                return new VerifyCodeCommand(
                        this.username(),
                        this.password(),
                        this.phone(),
                        this.code()
                );
        }
}
