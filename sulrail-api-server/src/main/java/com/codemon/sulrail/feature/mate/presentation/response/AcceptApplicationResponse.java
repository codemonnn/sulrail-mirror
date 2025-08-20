package com.codemon.sulrail.feature.mate.presentation.response;

public record AcceptApplicationResponse(
        Boolean success,
        Long mateChatRoomId
) {
}
