package com.codemon.sulrail.external.ai.config;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class AiConfig {
    @Bean
    public String stationRecommendPrompt() throws IOException {
        ClassPathResource resource = new ClassPathResource("prompts/recommend_station_prompt.txt");
        return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }

    @Bean
    public String placePlanRecommendPrompt() throws IOException {
        ClassPathResource resource = new ClassPathResource("prompts/recommend_place_plan_prompt.txt");
        return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }

    @Bean
    public String mealPlanRecommendPrompt() throws IOException {
        ClassPathResource resource = new ClassPathResource("prompts/recommend_meal_plan_prompt.txt");
        return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }

    @Bean
    ChatClient stationRecommendChatClient(ChatClient.Builder builder, String stationRecommendPrompt) {
        return builder.defaultSystem(stationRecommendPrompt)
                .build();
    }

    @Bean
    ChatClient placePlanRecommendChatClient(ChatClient.Builder builder, String placePlanRecommendPrompt) {
        return builder.defaultSystem(placePlanRecommendPrompt)
                .build();
    }

    @Bean
    ChatClient mealPlanRecommendChatClient(ChatClient.Builder builder, String mealPlanRecommendPrompt) {
        return builder.defaultSystem(mealPlanRecommendPrompt)
                .build();
    }
}