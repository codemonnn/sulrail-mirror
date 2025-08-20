package com.codemon.sulrail.feature.auth.application.command;

public record VerifyCodeCommand(
        String username,
        String password,
        String phone,
        String code
) {
}
