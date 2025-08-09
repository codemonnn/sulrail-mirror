package com.codemon.sulrail.train.application.result;

import com.codemon.sulrail.train.presentation.response.TrainApiResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record TrainRouteResult(
        List<Route> routes,
        boolean hasNext
) {
    // 서비스에서 최종 페이징 결과 만들 때
    public static TrainRouteResult of(List<Route> routes, boolean hasNext) {
        return new TrainRouteResult(routes, hasNext);
    }

    // 클라이언트(외부 API 호출부)에서는 아직 hasNext를 모름 → 임시로 false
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
