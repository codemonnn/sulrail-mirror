package com.codemon.sulrail.feature.schedule.persistence.dto;

import com.codemon.sulrail.feature.schedule.domain.PlacePlan;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;


@Setter
@Getter
public class PlacePlanDto extends PlanDto {
    private Long placeId;

    private PlacePlanDto(LocalDate date, LocalTime startTime, Double sequence, Long placeId) {
        super(date, startTime, sequence);
        this.placeId = placeId;
    }

    public static PlacePlanDto from(PlacePlan placePlan) {
        return new PlacePlanDto(
                placePlan.getDate(),
                placePlan.getStartTime(),
                placePlan.getSequence(),
                placePlan.getPlace().getId()
        );
    }
}
