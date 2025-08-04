package com.codemon.sulrail.chat.presentation.response;

import com.codemon.sulrail.chat.application.result.SearchChatRoomIdsResult;

import java.util.List;

public record SearchChatRoomIdsResponse(
        Boolean success,
        List<Long> ids
) {
    public static SearchChatRoomIdsResponse from(SearchChatRoomIdsResult result) {
        return new SearchChatRoomIdsResponse(true, result.chatRoomIds().stream().toList());
    }
}
