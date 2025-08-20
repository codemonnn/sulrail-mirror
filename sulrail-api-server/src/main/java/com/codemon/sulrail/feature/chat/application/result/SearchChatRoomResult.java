package com.codemon.sulrail.feature.chat.application.result;

import com.codemon.sulrail.feature.chat.domain.ChatRoomType;
import com.codemon.sulrail.feature.chat.persistencce.po.ChatRoomPo;

import java.time.LocalDateTime;
import java.util.List;

public record SearchChatRoomResult(
        List<ChatRoomResult> chatRooms
) {
    public static SearchChatRoomResult of(List<ChatRoomPo> pos) {
        return new SearchChatRoomResult(pos.stream().map(ChatRoomResult::from).toList());
    }

    public record ChatRoomResult(
            Long id,
            String title,
            ChatRoomType chatRoomType,
            Boolean isHost,
            Boolean isMuted,
            Integer unreadCount,
            String lastMessage,
            LocalDateTime lastMessageTime,
            Integer memberSize,
            List<String> images
    ) {
        public static ChatRoomResult from(ChatRoomPo po) {
            return new ChatRoomResult(
                    po.chatRoom().id(),
                    po.chatRoom().title(),
                    po.chatRoom().chatRoomType(),
                    po.chatRoom().isHost(),
                    po.chatRoom().isMuted(),
                    (int) Math.min(po.chatRoom().unreadCount(), 99L),
                    po.chatRoom().lastMessageContent(),
                    po.chatRoom().lastMessageTime(),
                    po.images().size() + 1,
                    po.images().subList(0, Math.min(po.images().size(), 4))
            );
        }
    }
}
