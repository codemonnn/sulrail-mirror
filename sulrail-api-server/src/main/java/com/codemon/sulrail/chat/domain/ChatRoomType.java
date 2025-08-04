package com.codemon.sulrail.chat.domain;

import java.util.Optional;

public enum ChatRoomType {
    APPLY, MATE;

    public static Optional<ChatRoomType> of(String name) {
        try {
            return Optional.of(ChatRoomType.valueOf(name));
        } catch (IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }
    }
}
