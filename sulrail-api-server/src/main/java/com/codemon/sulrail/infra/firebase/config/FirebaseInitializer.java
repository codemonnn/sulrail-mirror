package com.codemon.sulrail.infra.firebase.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;

@Configuration
@EnableScheduling
@Slf4j
public class FirebaseInitializer {
    private static final String FIREBASE_KEY_ENV_NAME = "FIREBASE_SERVICE_KEY";

    @PostConstruct
    public void initialize() {
        String encodedFirebaseKey = System.getenv(FIREBASE_KEY_ENV_NAME);
        log.info(encodedFirebaseKey);
        byte[] decodedFirebaseKey = Base64.getDecoder().decode(encodedFirebaseKey);

        try (InputStream inputStream = new ByteArrayInputStream(decodedFirebaseKey)) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(inputStream))
                    .build();

            if (FirebaseApp.getApps().isEmpty()){
                FirebaseApp.initializeApp(options);
            }
        }
        catch (Exception e) {
            log.error("Firebase 초기화 중 오류 발생", e);
        }
    }

    @Bean
    public FirebaseMessaging firebaseMessaging() {
        return FirebaseMessaging.getInstance();
    }
}
