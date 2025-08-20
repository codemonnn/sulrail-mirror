package com.codemon.sulrail.feature.schedule.domain;

import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.schedule.constant.PlanTypeConstant;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@DiscriminatorValue(value = PlanTypeConstant.PLACE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class PlacePlan extends Plan {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;

    @Builder
    public PlacePlan(Schedule schedule, LocalDate date, LocalTime startTime, Double sequence, Place place) {
        super(schedule, date, startTime, sequence);
        this.place = place;
    }
}
