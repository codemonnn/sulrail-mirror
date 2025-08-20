package com.codemon.sulrail.feature.schedule.persistence.dto;

import com.codemon.sulrail.feature.schedule.domain.TrainPlan;
import com.codemon.sulrail.feature.schedule.application.option.TrainType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Setter
@Getter
public class TrainPlanDto extends PlanDto {
    private TrainType trainType;
    private Long departureStationId;
    private Long arrivalStationId;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;

    private TrainPlanDto(
            LocalDate date,
            LocalTime startTime,
            Double sequence,
            TrainType trainType,
            Long departureStationId,
            Long arrivalStationId,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime
    ) {
        super(date, startTime, sequence);
        this.trainType = trainType;
        this.departureStationId = departureStationId;
        this.arrivalStationId = arrivalStationId;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
    }

    public static TrainPlanDto from(TrainPlan trainPlan) {
        return new TrainPlanDto(
                trainPlan.getDate(),
                trainPlan.getStartTime(),
                trainPlan.getSequence(),
                trainPlan.getTrainType(),
                trainPlan.getDepartureStation().getId(),
                trainPlan.getArrivalStation().getId(),
                trainPlan.getDepartureTime(),
                trainPlan.getArrivalTime()
        );
    }
}
