package com.codemon.sulrail.infra.ai.application.result;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class RecommendStationResult {
    private List<StationRecommendation> recommendations;

    @Setter
    @Getter
    public static class StationRecommendation {
        private String regionCode;
        private String stationCode;
        private Integer stayRatio;
    }
}
