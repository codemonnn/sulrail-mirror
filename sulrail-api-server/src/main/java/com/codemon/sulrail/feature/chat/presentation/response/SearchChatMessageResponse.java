package com.codemon.sulrail.feature.chat.presentation.response;

import com.codemon.sulrail.feature.chat.application.result.SearchChatMessageResult;
import com.codemon.sulrail.feature.chat.domain.MessageType;

import java.time.LocalDateTime;
import java.util.List;

public record SearchChatMessageResponse(
        Boolean success,
        Boolean hasNext,
        List<ChatMessage> messages
) {
    public static SearchChatMessageResponse from(SearchChatMessageResult result) {
        return new SearchChatMessageResponse(true, result.hasNext(), result.messages().stream().map(ChatMessage::from).toList());
    }

    public record ChatMessage(
            Long id,
            String content,
            MessageType type,
            LocalDateTime sentAt,
            Long senderId
    ) {
        public static ChatMessage from(SearchChatMessageResult.ChatMessageResult result) {
            return new ChatMessage(
                    result.id(),
                    result.content(),
                    result.messageType(),
                    result.sentAt(),
                    result.senderId()
            );
        }
    }
}
