package com.codemon.sulrail.schedule.persistence.po;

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

    @Builder
    public SearchVPlaceCommand(
            List<Float> textVector,
            Integer limit,
            Double latitude,
            Double longitude,
            Float distance,
            String firstCategory,
            List<String> secondCategories
    ) {
        this.textVector = textVector;
        this.limit = limit;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distance = distance;
        this.firstCategory = firstCategory;
        this.secondCategories = secondCategories;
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
