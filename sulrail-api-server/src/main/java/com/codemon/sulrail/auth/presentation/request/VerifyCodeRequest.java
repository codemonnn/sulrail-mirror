package com.codemon.sulrail.auth.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record VerifyCodeRequest(
        @Pattern(regexp = "^\\d{11}$", message = "전화번호는 숫자 11자리여야 합니다.")
        String phone,
        @NotNull
        String username,
        @Pattern(regexp = "^[a-zA-Z0-9~!@#$%^&*()_+]{8,20}$", message = "비밀번호는 숫자와 영대소문자, 일부 특수문자로 이루어진 8-20자여야 합니다.")
        String password,
        @NotBlank
        String code
) {
}
