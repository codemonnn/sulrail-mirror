package com.codemon.sulrail.feature.auth.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class RandomCodeGenerator implements CodeGenerator {
    private final SecureRandom random = new SecureRandom();

    public String generate() {
        int number = random.nextInt(1_000_000);

        return String.format("%06d", number);
    }
}
