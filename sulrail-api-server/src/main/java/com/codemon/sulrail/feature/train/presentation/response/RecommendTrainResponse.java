package com.codemon.sulrail.feature.train.presentation.response;

import com.codemon.sulrail.feature.train.application.result.RecommendTrainResult;

import java.time.LocalDateTime;
import java.util.List;

public record RecommendTrainResponse(
        Boolean success,
        Long planId,
        List<Recommend> recommends
) {
    public static RecommendTrainResponse from(RecommendTrainResult result) {
        List<Recommend> recommends = result.recommends().stream()
                .map(Recommend::from)
                .toList();

        return new RecommendTrainResponse(
                true,
                result.planId(),
                recommends
        );
    }

    public record Recommend(
            DepStation depStation,
            ArrStation arrStation,
            Train train
    ) {
        public static Recommend from(RecommendTrainResult.RecommendResult recommend) {
            return new Recommend(
                    DepStation.from(recommend.depStation()),
                    ArrStation.from(recommend.arrStation()),
                    Train.from(recommend.train())
            );
        }
    }

    public record DepStation(
            Long stationId,
            String depPlaceName,
            String stationCode,
            Double latitude,
            Double longitude
    ) {
        public static DepStation from(RecommendTrainResult.DepStationResult depStation) {
            return new DepStation(
                    depStation.stationId(),
                    depStation.depPlaceName(),
                    depStation.stationCode(),
                    depStation.latitude(),
                    depStation.longitude()
            );
        }
    }

    public record ArrStation(
            Long stationId,
            String arrPlaceName,
            String stationCode,
            Double latitude,
            Double longitude
    ) {
        public static ArrStation from(RecommendTrainResult.ArrStationResult arrStation) {
            return new ArrStation(
                    arrStation.stationId(),
                    arrStation.arrPlaceName(),
                    arrStation.stationCode(),
                    arrStation.latitude(),
                    arrStation.longitude()
            );
        }
    }

    public record Train(
            int trainNo,
            String trainGradeName,
            LocalDateTime depPlanTime,
            LocalDateTime arrPlanTime,
            String recommendationReason
    ) {
        public static Train from(RecommendTrainResult.TrainResult train) {
            return new Train(
                    train.trainNo(),
                    train.trainGradeName(),
                    train.depPlanTime(),
                    train.arrPlanTime(),
                    train.recommendationReason()
            );
        }
    }
}
