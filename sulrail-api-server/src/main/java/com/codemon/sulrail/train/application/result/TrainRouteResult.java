package com.codemon.sulrail.train.application.result;

import com.codemon.sulrail.train.presentation.response.TrainApiResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record TrainRouteResult(
        List<Route> routes,
        int totalCount,
        int pageNo,
        int numOfRows
) {
    public static TrainRouteResult of(List<Route> routes, int totalCount, int pageNo, int numOfRows) {
        return new TrainRouteResult(routes, totalCount, pageNo, numOfRows);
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