package com.codemon.sulrail.external.ai.application.result;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class RecommendPlacePlanResult {
    private List<PlacePlanRecommendation> recommendations;

    @Setter
    @Getter
    public static class PlacePlanRecommendation {
        private Long placeId;
        private LocalDateTime time;
    }
}
