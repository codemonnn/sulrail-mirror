package com.codemon.sulrail.feature.member.presentation.response;

public record CheckNicknameUniquenessResponse(
        Boolean success,
        Boolean isUnique
) {
}
