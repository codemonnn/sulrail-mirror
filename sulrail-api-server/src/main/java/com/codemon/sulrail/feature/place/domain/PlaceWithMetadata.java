package com.codemon.sulrail.feature.place.domain;

import com.google.errorprone.annotations.Immutable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "place_with_metadata")
@Immutable
public class PlaceWithMetadata {
    @Id
    @Column(name = "place_id")
    private Long placeId;

    @Column(name = "place_first_category_id")
    private Long firstCategoryId;

    @Column(name = "place_first_category_name")
    private String firstCategoryName;

    @Column(name = "place_second_category_id")
    private Long secondCategoryId;

    @Column(name = "place_second_category_name")
    private String secondCategoryName;

    @Column(nullable = false)
    private String placeName;

    private LocalTime startTime;

    private String lotAddress;

    private String streetAddress;

    private Double latitude;

    private Double longitude;

    private Long regionId;

    private String regionCode;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
