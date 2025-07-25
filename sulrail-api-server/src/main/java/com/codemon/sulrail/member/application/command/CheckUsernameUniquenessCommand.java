package com.codemon.sulrail.member.application.command;

public record CheckUsernameUniquenessCommand(
        String username,
        String key
) {}
