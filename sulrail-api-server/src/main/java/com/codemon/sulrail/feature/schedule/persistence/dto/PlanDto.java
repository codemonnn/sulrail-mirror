package com.codemon.sulrail.feature.schedule.persistence.dto;


import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.CLASS,
        include = JsonTypeInfo.As.PROPERTY,
        property = "@class"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = TrainPlanDto.class, name = "train"),
        @JsonSubTypes.Type(value = PlacePlanDto.class, name = "place")
})
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Setter
@Getter
public abstract class PlanDto {
    private LocalDate date;
    private LocalTime startTime;
    private Double sequence;
}
