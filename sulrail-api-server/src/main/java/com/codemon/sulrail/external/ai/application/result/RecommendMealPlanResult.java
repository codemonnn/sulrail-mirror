package com.codemon.sulrail.external.ai.application.result;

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
        Long placeId;
        LocalDateTime time;
    }
}
