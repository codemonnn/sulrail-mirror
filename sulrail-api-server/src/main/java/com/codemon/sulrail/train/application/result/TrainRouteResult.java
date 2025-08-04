package com.codemon.sulrail.train.application.result;

import com.codemon.sulrail.train.presentation.response.TrainApiResponse;

import java.util.List;

public record TrainRouteResult(
        boolean success,
        Result result
) {
    public static TrainRouteResult of(List<ItemResult> route, int totalCount, int pageNo, int numOfRows) {
        return new TrainRouteResult(true, new Result(route, totalCount, pageNo, numOfRows));
    }

    public record Result(
            List<ItemResult> route,
            int totalCount,
            int pageNo,
            int numOfRows
    ) {}

    public record ItemResult(
            int trainNo,
            String depPlaceName,
            String arrPlaceName,
            String depPlanTime,
            String arrPlanTime,
            String trainGradeName,
            int adultCharge
    ) {
        public static ItemResult from(TrainApiResponse.Item item) {
            return new ItemResult(
                    item.getTrainno(),
                    item.getDepplacename(),
                    item.getArrplacename(),
                    item.getDepplandtime(),
                    item.getArrplandtime(),
                    item.getTraingradename(),
                    item.getAdultcharge()
            );
        }
    }
}
