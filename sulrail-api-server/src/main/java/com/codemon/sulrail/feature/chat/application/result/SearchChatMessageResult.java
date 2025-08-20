package com.codemon.sulrail.feature.chat.application.result;

import com.codemon.sulrail.feature.chat.domain.ChatMessage;
import com.codemon.sulrail.feature.chat.domain.MessageType;
import org.springframework.data.domain.Slice;

import java.time.LocalDateTime;
import java.util.List;

public record SearchChatMessageResult(
        Boolean hasNext,
        List<ChatMessageResult> messages
) {
    public static SearchChatMessageResult from(Slice<ChatMessage> messageSlice) {
        return new SearchChatMessageResult(
                messageSlice.hasNext(),
                messageSlice.getContent().stream().map(ChatMessageResult::from).toList()
        );
    }

    public record ChatMessageResult(
            Long id,
            String content,
            MessageType messageType,
            LocalDateTime sentAt,
            Long senderId
    ) {
        public static ChatMessageResult from(ChatMessage message) {
            return new ChatMessageResult(
                    message.getId(),
                    message.getContent(),
                    message.getType(),
                    message.getSentAt(),
                    message.getSender().getId()
            );
        }
    }
}
