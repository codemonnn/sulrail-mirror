package com.codemon.sulrail.infra.external.ocr.config;

import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.vision.v1.ImageAnnotatorClient;
import com.google.cloud.vision.v1.ImageAnnotatorSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VisionConfig {
    @Bean
    public ImageAnnotatorClient imageAnnotatorClient(GoogleCredentials ocrGoogleCredentials) throws Exception {
        ImageAnnotatorSettings settings = ImageAnnotatorSettings.newBuilder()
                .setCredentialsProvider(FixedCredentialsProvider.create(ocrGoogleCredentials))
                .build();
        return ImageAnnotatorClient.create(settings);
    }
}
