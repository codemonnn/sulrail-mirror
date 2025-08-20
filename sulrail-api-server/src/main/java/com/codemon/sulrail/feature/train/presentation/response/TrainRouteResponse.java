package com.codemon.sulrail.feature.train.presentation.response;

import com.codemon.sulrail.feature.train.application.result.TrainRouteResult;

import java.time.LocalDateTime;
import java.util.List;

public record TrainRouteResponse(
        boolean success,
        List<Route> route,
        boolean hasNext
) {
    public static TrainRouteResponse from(
            List<TrainRouteResult.Route> routes,
            boolean hasNext
    ) {
        return new TrainRouteResponse(
                true,
                routes.stream().map(Route::from).toList(),
                hasNext
        );
    }

    public record Route(
            int trainNo,
            String depPlaceName,
            String arrPlaceName,
            LocalDateTime depPlanTime,
            LocalDateTime arrPlanTime,
            String trainGradeName,
            int adultCharge
    ) {
        public static Route from(TrainRouteResult.Route r) {
            return new Route(
                    r.trainNo(),
                    r.depPlaceName(),
                    r.arrPlaceName(),
                    r.depPlanTime(),
                    r.arrPlanTime(),
                    r.trainGradeName(),
                    r.adultCharge()
            );
        }
    }
}
