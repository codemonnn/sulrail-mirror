package com.codemon.sulrail.feature.schedule.domain;

import com.codemon.sulrail.feature.schedule.application.option.TrainType;
import com.codemon.sulrail.feature.schedule.constant.PlanTypeConstant;
import com.codemon.sulrail.feature.train.domain.Station;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue(value = PlanTypeConstant.TRAIN)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class TrainPlan extends Plan {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TrainType trainType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departure_station_id")
    private Station departureStation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arrival_station_id")
    private Station arrivalStation;

    @Column(nullable = false)
    private LocalDateTime departureTime;

    @Column(nullable = false)
    private LocalDateTime arrivalTime;

    @Builder
    public TrainPlan(
            Schedule schedule,
            Double sequence,
            TrainType trainType,
            Station departureStation,
            Station arrivalStation,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime
    ) {
        super(schedule, departureTime.toLocalDate(), departureTime.toLocalTime(), sequence);
        this.trainType = trainType;
        this.departureStation = departureStation;
        this.arrivalStation = arrivalStation;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
    }
}
