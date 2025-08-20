package com.codemon.sulrail.feature.stamp.util;

public final class GeoBounds {
    private static final double EARTH_M_PER_DEG = 111_320.0;

    private GeoBounds() { }

    /** 중심 좌표(lat, lon)와 반경(m)으로 바운딩 박스(min/max 위·경도) 계산 */
    public static Box around(double lat, double lon, double radiusMeters) {
        double latDelta = radiusMeters / EARTH_M_PER_DEG;
        double lonDelta = radiusMeters / (EARTH_M_PER_DEG * Math.cos(Math.toRadians(lat)));

        double minLat = lat - latDelta;
        double maxLat = lat + latDelta;
        double minLon = lon - lonDelta;
        double maxLon = lon + lonDelta;

        return new Box(minLat, maxLat, minLon, maxLon);
    }
    public record Box(double minLat, double maxLat, double minLon, double maxLon) {}
}
