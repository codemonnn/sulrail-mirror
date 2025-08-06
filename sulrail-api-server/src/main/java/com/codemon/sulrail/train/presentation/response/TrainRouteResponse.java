package com.codemon.sulrail.train.presentation.response;

import com.codemon.sulrail.train.application.result.TrainRouteResult;

import java.time.LocalDateTime;
import java.util.List;

public record TrainRouteResponse(
        boolean success,
        List<Route> route,
        int totalCount,
        int pageNo,
        int numOfRows
) {

    public static TrainRouteResponse from(TrainRouteResult result) {
        return new TrainRouteResponse(
                true,
                result.routes().stream().map(Route::from).toList(),
                result.totalCount(),
                result.pageNo(),
                result.numOfRows()
        );
    }

    public record Route(
            int trainNo,
            String depPlaceName,
            String arrPlaceName,
            LocalDateTime depPlanTime,
            LocalDateTime  arrPlanTime,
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
