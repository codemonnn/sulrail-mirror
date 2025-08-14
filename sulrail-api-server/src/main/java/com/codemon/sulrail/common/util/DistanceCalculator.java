package com.codemon.sulrail.common.util;

public final class DistanceCalculator {
    public static Double calculateDistanceByKilo(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dLon / 2), 2);

        double c = 2 * Math.asin(Math.sqrt(a));

        return 6371.0 * c;
    }

    public static Integer calculateDistanceByMeter(double lat1, double lon1, double lat2, double lon2) {
        return (int) (calculateDistanceByKilo(lat1, lon1, lat2, lon2) * 1000);
    }
}
