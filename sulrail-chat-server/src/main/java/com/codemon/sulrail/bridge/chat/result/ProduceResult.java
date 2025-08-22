package com.codemon.sulrail.bridge.chat.result;

import java.time.LocalDateTime;

public record ProduceResult(
        LocalDateTime sentAt,
        Long sequence
) {
}
