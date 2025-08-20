package com.codemon.sulrail.feature.place.application;

import com.codemon.sulrail.feature.place.domain.OcrFailReason;
import org.threeten.bp.Duration;

public interface OcrPort {

    interface Result { }

    final class Success implements Result {
        private final String text;
        public Success(String text) { this.text = text; }
        public String text() { return text; }
    }

    final class Failure implements Result {
        private final OcrFailReason reason;
        private final String message;
        public Failure(OcrFailReason reason, String message) {
            this.reason = reason;
            this.message = message;
        }
        public OcrFailReason reason() { return reason; }
        public String message() { return message; }
    }

    Result extractText(byte[] bytes, String contentType, Duration timeout);
}
