package com.codemon.sulrail.infra.external.ocr.presentation;

import com.codemon.sulrail.infra.external.ocr.application.OcrDebugService;
import com.codemon.sulrail.place.util.AddressMatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.threeten.bp.Duration;

@RestController
@RequestMapping("/ocr")
@RequiredArgsConstructor
public class OcrDebugController {

    private final OcrDebugService ocrDebugService;
    private final AddressMatcher addressMatcher;
    /**
     * OCR 디버그: 업로드된 이미지에서 인식된 텍스트를 그대로 반환
     * - form-data: file (required), timeoutMs (optional)
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> debug(
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "timeoutMs", required = false, defaultValue = "10000") long timeoutMs
    ) throws Exception {

        byte[] bytes = file.getBytes();
        String contentType = file.getContentType();

        var resp = ocrDebugService.run(bytes, contentType, timeoutMs);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/verify-debug")
    public ResponseEntity<?> verifyDebug(
            @RequestPart("file") MultipartFile file,
            @RequestParam String placeName,
            @RequestParam(required = false) String streetAddr,
            @RequestParam(required = false) String lotAddr,
            @RequestParam(defaultValue = "10000") long timeoutMs
    ) {
        var resp = addressMatcher.verifyDebug(
                file, placeName, streetAddr, lotAddr, Duration.ofMillis(timeoutMs)
        );
        return ResponseEntity.ok(resp);
    }
}
