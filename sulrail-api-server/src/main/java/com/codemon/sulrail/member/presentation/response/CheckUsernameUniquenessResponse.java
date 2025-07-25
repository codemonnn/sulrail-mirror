package com.codemon.sulrail.member.presentation.response;

public record CheckUsernameUniquenessResponse(
        Boolean success,
        Boolean isUnique
) {
}
