package com.codemon.sulrail.external.messaging.application.result;

import java.time.LocalDateTime;

public record ProduceEventResult(
        LocalDateTime sentAt,
        Long sequence
) {
}
