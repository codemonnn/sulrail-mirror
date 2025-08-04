package com.codemon.sulrail.train.presentation.response;

import java.util.List;

public class TrainRouteResponse {

    private final boolean success;
    private final List<Route> route;

    public TrainRouteResponse(boolean success, List<Route> route) {
        this.success = success;
        this.route = route;
    }

    public boolean isSuccess() { return success; }
    public List<Route> getRoute() { return route; }

    public static class Route {
        private final int trainno;
        private final String depplacename;
        private final String arrplacename;
        private final String depplandtime;
        private final String arrplandtime;
        private final String traingradename;


        public Route(int trainno, String depplacename, String arrplacename, String depplandtime, String arrplandtime, String traingradename, int adultcharge) {
            this.trainno = trainno;
            this.depplacename = depplacename;
            this.arrplacename = arrplacename;
            this.depplandtime = depplandtime;
            this.arrplandtime = arrplandtime;
            this.traingradename = traingradename;
        }

        public int getTrainno() { return trainno; }
        public String getDepplacename() { return depplacename; }
        public String getArrplacename() { return arrplacename; }
        public String getDepplandtime() { return depplandtime; }
        public String getArrplandtime() { return arrplandtime; }
        public String getTraingradename() { return traingradename; }
    }
}

