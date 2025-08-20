package com.codemon.sulrail.feature.schedule.application.util;


import com.codemon.sulrail.feature.train.application.result.TrainRouteResult;

import java.time.Duration;
import java.time.LocalDateTime;

public record TrainRoute(
        int trainNo,
        String depPlaceName,
        String arrPlaceName,
        LocalDateTime depPlanTime,
        LocalDateTime arrPlanTime,
        String trainGradeName,
        int adultCharge,
        String depStationCode,
        String arrStationCode,
        Long sectionTime
) {
    static TrainRoute of(
            TrainRouteResult.Route route,
            String depStationCode,
            String arrStationCode
    ) {
        return new TrainRoute(
                route.trainNo(),
                route.depPlaceName(),
                route.arrPlaceName(),
                route.depPlanTime(),
                route.arrPlanTime(),
                route.trainGradeName(),
                route.adultCharge(),
                depStationCode,
                arrStationCode,
                Duration.between(route.depPlanTime(), route.arrPlanTime()).toMinutes()
        );
    }
}