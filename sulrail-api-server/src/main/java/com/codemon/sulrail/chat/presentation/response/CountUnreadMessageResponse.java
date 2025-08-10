package com.codemon.sulrail.chat.presentation.response;

public record CountUnreadMessageResponse(
        Boolean success,
        Integer count
) {
}
