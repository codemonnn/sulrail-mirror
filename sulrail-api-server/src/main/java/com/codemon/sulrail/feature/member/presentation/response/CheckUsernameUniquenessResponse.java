package com.codemon.sulrail.feature.member.presentation.response;

public record CheckUsernameUniquenessResponse(
        Boolean success,
        Boolean isUnique
) {
}
