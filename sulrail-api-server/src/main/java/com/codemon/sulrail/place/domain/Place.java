package com.codemon.sulrail.place.domain;


import com.codemon.sulrail.region.domain.Region;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity(name = "BASE_PLAN")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Place {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "place_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id", nullable = false)
    private Region region;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_second_category_id", nullable = false)
    private PlaceSecondCategory placeSecondCategory;

    @Column(nullable = false)
    private String name;

    private String streetAddress;

    private String lotAddress;

    private LocalTime startTime;

    private LocalTime endTime;

    private Double latitude;

    private Double longitude;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Place(Region region, PlaceSecondCategory placeSecondCategory, String name, String streetAddress, String lotAddress, LocalTime startTime, LocalTime endTime, Double latitude, Double longitude) {
        this.region = region;
        this.placeSecondCategory = placeSecondCategory;
        this.name = name;
        this.streetAddress = streetAddress;
        this.lotAddress = lotAddress;
        this.startTime = startTime;
        this.endTime = endTime;
        this.latitude = latitude;
        this.longitude = longitude;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }
}
