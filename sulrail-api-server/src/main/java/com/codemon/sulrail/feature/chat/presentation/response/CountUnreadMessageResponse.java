package com.codemon.sulrail.feature.chat.presentation.response;

public record CountUnreadMessageResponse(
        Boolean success,
        Integer count
) {
}
