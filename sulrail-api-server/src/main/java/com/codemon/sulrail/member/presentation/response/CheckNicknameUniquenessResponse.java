package com.codemon.sulrail.member.presentation.response;

public record CheckNicknameUniquenessResponse(
        Boolean success,
        Boolean isUnique
) {
}
