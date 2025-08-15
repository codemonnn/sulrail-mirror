package com.codemon.sulrail.infra.external.ocr.application;

import com.codemon.sulrail.place.application.OcrPort;
import com.codemon.sulrail.place.domain.OcrFailReason;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.threeten.bp.Duration;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OcrDebugService {

    private final OcrPort ocrPort;

    public OcrDebugResponse run(byte[] bytes, String contentType, long timeoutMs) {
        Duration timeout = Duration.ofMillis(timeoutMs > 0 ? timeoutMs : 10000);

        OcrPort.Result result = ocrPort.extractText(bytes, contentType, timeout);

        if (result instanceof OcrPort.Success s) {
            String text = s.text();
            List<String> lines = Arrays.stream(text.replace('\r','\n').split("\n"))
                    .map(String::trim)
                    .filter(l -> !l.isEmpty())
                    .toList();
            return OcrDebugResponse.success(text, lines, contentType, bytes.length);
        } else if (result instanceof OcrPort.Failure f) {
            return OcrDebugResponse.failure(f.reason(), f.message(), contentType, bytes.length);
        } else {
            return OcrDebugResponse.failure(OcrFailReason.OCR_ERROR, "unknown result", contentType, bytes.length);
        }
    }

    // DTO
    public record OcrDebugResponse(
            boolean ok,
            String text,
            List<String> lines,
            String contentType,
            int size,
            String failReason,
            String failMessage
    ) {
        public static OcrDebugResponse success(String text, List<String> lines, String ct, int size) {
            return new OcrDebugResponse(true, text, lines, ct, size, null, null);
        }
        public static OcrDebugResponse failure(OcrFailReason reason, String msg, String ct, int size) {
            return new OcrDebugResponse(false, null, List.of(), ct, size,
                    reason != null ? reason.name() : "UNKNOWN", msg);
        }
    }
}
