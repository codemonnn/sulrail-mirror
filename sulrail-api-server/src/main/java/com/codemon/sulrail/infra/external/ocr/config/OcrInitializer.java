package com.codemon.sulrail.infra.external.ocr.config;

import com.google.auth.oauth2.GoogleCredentials;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;

@Configuration
@EnableScheduling
@Slf4j
public class OcrInitializer {
    private static final String OCR_KEY_ENV_NAME = "OCR_SERVICE_KEY";

    @Bean
    public GoogleCredentials ocrGoogleCredentials() throws IOException {
        String b64 = System.getenv(OCR_KEY_ENV_NAME);
        if (b64 == null || b64.isBlank()) {
            throw new IllegalStateException(OCR_KEY_ENV_NAME + " is not set");
        }
        byte[] decoded = Base64.getDecoder().decode(b64);

        GoogleCredentials creds = GoogleCredentials
                .fromStream(new ByteArrayInputStream(decoded))
                .createScoped(List.of("https://www.googleapis.com/auth/cloud-platform"));

        log.info("Loaded {} (len={})", OCR_KEY_ENV_NAME, b64.length());
        return creds;
    }
}
