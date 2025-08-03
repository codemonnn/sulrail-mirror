package com.codemon.sulrail.train.application.result;

public record TrainRouteResult(
        int trainNo,
        String depPlace,
        String arrPlace,
        String depTime,
        String arrTime,
        String trainGrade,
        int adultCharge
) {
}
