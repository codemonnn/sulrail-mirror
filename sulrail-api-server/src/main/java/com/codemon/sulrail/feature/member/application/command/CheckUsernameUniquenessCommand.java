package com.codemon.sulrail.feature.member.application.command;

public record CheckUsernameUniquenessCommand(
        String username,
        String key
) {}
