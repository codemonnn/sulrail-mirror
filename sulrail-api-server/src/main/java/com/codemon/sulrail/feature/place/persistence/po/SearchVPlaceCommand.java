package com.codemon.sulrail.feature.place.persistence.po;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
public class SearchVPlaceCommand {
    private List<Float> textVector;
    private Integer limit;
    private Double latitude;
    private Double longitude;
    private Float distance;
    private String firstCategory;
    private List<String> secondCategories;
    private Float threshold;
    private Boolean isRandom;

    @Builder
    public SearchVPlaceCommand(
            List<Float> textVector,
            Integer limit,
            Double latitude,
            Double longitude,
            Float distance,
            String firstCategory,
            List<String> secondCategories,
            Float threshold,
            Boolean isRandom
    ) {
        this.textVector = textVector;
        this.limit = limit;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distance = distance;
        this.firstCategory = firstCategory;
        this.secondCategories = secondCategories;
        this.threshold = threshold;
        this.isRandom = Boolean.TRUE.equals(isRandom);
    }

    public static class SearchVPlaceCommandBuilder {
        public SearchVPlaceCommandBuilder geoInfo(Double latitude, Double longitude, Float distance) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.distance = distance;
            return this;
        }
    }
}
