package com.codemon.sulrail.train.presentation.response;

import java.util.List;

public class TrainRouteResponse {
    private final boolean success;
    private final List<TrainApiResponse.Item> route;

    public TrainRouteResponse(boolean success, List<TrainApiResponse.Item> route) {
        this.success = success;
        this.route = route;
    }

    public boolean isSuccess() { return success; }
    public List<TrainApiResponse.Item> getRoute() { return route; }
}
