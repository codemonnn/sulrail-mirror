package com.codemon.sulrail.chat.domain;

import java.util.Optional;

public enum ChatRoomType {
    APPLY, MATE;

    public static Optional<ChatRoomType> of(String name) {
        for (ChatRoomType value : ChatRoomType.values()) {
            if (value.name().equals(name)) {
                return Optional.of(value);
            }
        }

        return Optional.empty();
    }
}
