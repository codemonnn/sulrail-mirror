package com.codemon.sulrail.feature.train.application.result;

import com.codemon.sulrail.feature.train.presentation.response.TrainApiResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record TrainRouteResult(
        List<Route> routes,
        boolean hasNext
) {

    public static TrainRouteResult of(List<Route> routes, boolean hasNext) {
        return new TrainRouteResult(routes, hasNext);
    }

    public static TrainRouteResult only(List<Route> routes) {
        return new TrainRouteResult(routes, false);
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
        public static Route from(TrainApiResponse.Item item) {
            return new Route(
                    item.getTrainno(),
                    item.getDepplacename(),
                    item.getArrplacename(),
                    parseApiDateTime(item.getDepplandtime()),
                    parseApiDateTime(item.getArrplandtime()),
                    item.getTraingradename(),
                    item.getAdultcharge()
            );
        }

        private static LocalDateTime parseApiDateTime(String value) {
            return LocalDateTime.parse(value, DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        }
    }
}
