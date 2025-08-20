package com.codemon.sulrail.feature.chat.presentation.response;

import com.codemon.sulrail.feature.chat.application.result.SearchChatRoomIdsResult;

import java.util.List;

public record SearchChatRoomIdsResponse(
        Boolean success,
        List<Long> ids
) {
    public static SearchChatRoomIdsResponse from(SearchChatRoomIdsResult result) {
        return new SearchChatRoomIdsResponse(true, result.chatRoomIds().stream().toList());
    }
}
