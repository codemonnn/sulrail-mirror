package com.codemon.sulrail.train.application.result;

import java.time.LocalDateTime;
import java.util.List;

public record RecommendTrainResult(
        Long planId,
        List<RecommendResult> recommends
) {
    public static RecommendTrainResult of(Long planId, List<RecommendResult> recommends) {
        return new RecommendTrainResult(planId, recommends);
    }

    public record RecommendResult(
            DepStationResult depStation,
            ArrStationResult arrStation,
            TrainResult train
    ) {
        public static RecommendResult of(DepStationResult depStation, ArrStationResult arrStation, TrainResult train) {
            return new RecommendResult(depStation, arrStation, train);
        }
    }

    public record DepStationResult(
            String depPlaceName,
            String stationCode,
            Double latitude,
            Double longitude
    ) {

        public static DepStationResult of(String depPlaceName, String stationCode, Double latitude, Double longitude) {
            return new DepStationResult(depPlaceName, stationCode, latitude, longitude);
        }
    }

    public record ArrStationResult(
            String arrPlaceName,
            String stationCode,
            Double latitude,
            Double longitude
    ) {
        public static ArrStationResult of(String arrPlaceName, String stationCode, Double latitude, Double longitude) {
            return new ArrStationResult(arrPlaceName, stationCode, latitude, longitude);
        }

    }

    public record TrainResult(
            Integer trainNo,
            String trainGradeName,
            LocalDateTime depPlanTime,
            LocalDateTime arrPlanTime,
            String recommendationReason
    ) {
        public static TrainResult of(Integer trainNo, String trainGradeName,
                                     LocalDateTime depPlanTime, LocalDateTime arrPlanTime,
                                     String recommendationReason) {
            return new TrainResult(trainNo, trainGradeName, depPlanTime, arrPlanTime, recommendationReason);
        }
    }
}
