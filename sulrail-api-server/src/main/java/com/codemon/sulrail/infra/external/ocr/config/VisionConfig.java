package com.codemon.sulrail.infra.external.ocr.config;

import com.google.cloud.vision.v1.ImageAnnotatorClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VisionConfig {
    @Bean
    public ImageAnnotatorClient imageAnnotatorClient() throws Exception {
        return ImageAnnotatorClient.create();
    }
}
