package com.codemon.sulrail.infra.ai.application;


import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Service
@Slf4j
public class AiService {
    private final ChatClient stationRecommendChatClient;
    private final ChatClient placePlanRecommendChatClient;
    private final ChatClient mealPlanRecommendChatClient;
    private final ObjectMapper objectMapper;
}
