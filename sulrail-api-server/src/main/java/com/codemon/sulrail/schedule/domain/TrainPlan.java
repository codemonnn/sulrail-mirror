package com.codemon.sulrail.schedule.domain;

import com.codemon.sulrail.schedule.constant.PlanTypeConstant;
import com.codemon.sulrail.train.domain.Station;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@DiscriminatorValue(value = PlanTypeConstant.TRAIN)
public class TrainPlan extends Plan {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "start_station_id")
    private Station startStation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "end_station_id")
    private Station endStation;

    @Column(nullable = false)
    private LocalDateTime departTime;

    @Column(nullable = false)
    private LocalDateTime arriveTime;

    @Builder
    public TrainPlan(
            Schedule schedule,
            LocalTime startTime,
            Double sequence,
            Station startStation,
            Station endStation,
            LocalDateTime departTime,
            LocalDateTime arriveTime
    ) {
        super(schedule, departTime.toLocalDate(), startTime, sequence);
        this.startStation = startStation;
        this.endStation = endStation;
        this.departTime = departTime;
        this.arriveTime = arriveTime;
    }
}
