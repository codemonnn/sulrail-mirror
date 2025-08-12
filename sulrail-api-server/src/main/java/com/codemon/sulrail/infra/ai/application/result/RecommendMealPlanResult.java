package com.codemon.sulrail.infra.ai.application.result;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class RecommendMealPlanResult {
    List<Recommendation> recommendations;

    @Setter
    @Getter
    public static class Recommendation {
        LocalDateTime visitTime;
        Long placeId;
    }
}
