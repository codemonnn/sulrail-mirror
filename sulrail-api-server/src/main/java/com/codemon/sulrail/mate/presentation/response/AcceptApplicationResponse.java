package com.codemon.sulrail.mate.presentation.response;

public record AcceptApplicationResponse(
        Boolean success,
        Long mateChatRoomId
) {
}
