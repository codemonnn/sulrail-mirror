package com.codemon.sulrail.external.ai.application;

import com.codemon.sulrail.external.ai.application.command.RecommendStationCommand;
import com.codemon.sulrail.external.ai.application.command.RecommendMealPlanCommand;
import com.codemon.sulrail.external.ai.application.command.RecommendPlacePlanCommand;
import com.codemon.sulrail.external.ai.application.result.RecommendMealPlanResult;
import com.codemon.sulrail.external.ai.application.result.RecommendPlacePlanResult;
import com.codemon.sulrail.external.ai.application.result.RecommendStationResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Service
@Slf4j
public class AiService {
    private final ChatClient stationRecommendChatClient;
    private final ChatClient placePlanRecommendChatClient;
    private final ChatClient mealPlanRecommendChatClient;
    private final ObjectMapper objectMapper;

    public RecommendStationResult recommendStation(RecommendStationCommand command) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(command);

            String userInput = "아래부터는 사용자의 DB입니다.\n" + jsonPayload;

            return stationRecommendChatClient.prompt()
                    .user(userInput)
                    .call()
                    .entity(new ParameterizedTypeReference<>() {});
        } catch (JsonProcessingException e) {
            // TODO: 커스텀 예외 처리
            throw new RuntimeException("station recommendation 실패" + e.getMessage());
        }
    }

    public RecommendPlacePlanResult recommendPlacePlan(RecommendPlacePlanCommand command) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(command);

            String userInput = "아래부터는 사용자의 DB입니다.\n" + jsonPayload;

            return placePlanRecommendChatClient.prompt()
                    .user(userInput)
                    .call()
                    .entity(new ParameterizedTypeReference<>() {});
        } catch (JsonProcessingException e) {
            // TODO: 커스텀 예외 처리
            throw new RuntimeException("placePlan recommendation 실패" + e.getMessage());
        }
    }

    public RecommendMealPlanResult recommendMealPlan(RecommendMealPlanCommand command) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(command);

            String userInput = "아래부터는 사용자의 DB입니다.\n" + jsonPayload;

            return mealPlanRecommendChatClient.prompt()
                    .user(userInput)
                    .call()
                    .entity(new ParameterizedTypeReference<>() {});
        } catch (JsonProcessingException e) {
            // TODO: 커스텀 예외 처리
            throw new RuntimeException("placePlan recommendation 실패" + e.getMessage());
        }
    }
}
