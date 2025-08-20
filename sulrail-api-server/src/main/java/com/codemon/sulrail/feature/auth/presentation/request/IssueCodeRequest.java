package com.codemon.sulrail.feature.auth.presentation.request;

import jakarta.validation.constraints.Pattern;

public record IssueCodeRequest(
        @Pattern(regexp = "^\\d{11}$", message = "전화번호는 숫자 11자리여야 합니다.")
        String phone
) {
}
