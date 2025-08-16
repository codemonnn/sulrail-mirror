package com.codemon.sulrail.schedule.application.util;

import com.codemon.sulrail.place.persistence.po.VPlace;
import com.codemon.sulrail.schedule.application.option.TravelTheme;
import com.codemon.sulrail.schedule.domain.TrainPlan;
import com.codemon.sulrail.train.domain.Station;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


@Component
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class PlacePlanRecommender {
    private static final List<LocalTime> CANDIDATE_TIMES = List.of(LocalTime.of(13,30), LocalTime.of(19,30));
    private static final List<LocalTime> CANDIDATE_TIMES_EXTENDS = List.of(LocalTime.of(10,0), LocalTime.of(15,30));

    public List<RecommendedPlacePlan> recommendPlacePlans(
            String concept,
            List<Float> conceptVector,
            TravelTheme travelTheme,
            List<TrainPlan> trainPlans,
            boolean tightSchedule
    ) {
        // 추천받을 시간 배열 생성
        List<LocalTime> candidateTimes = getCandidateTimes(tightSchedule);

        // 기차 이동 플랜 간, 플레이스 방문 가능 시간 생성
        trainPlans.sort(Comparator.comparing(TrainPlan::getDepartureTime));
        List<TravelSegment> travelSegments = createSegments(trainPlans, candidateTimes);

        return null;
    }

    private List<LocalTime> getCandidateTimes(boolean tightSchedule) {
        List<LocalTime> candidateTimes = new ArrayList<>(CANDIDATE_TIMES);
        if (tightSchedule) {
            candidateTimes.addAll(CANDIDATE_TIMES_EXTENDS);
            Collections.sort(candidateTimes);
        }
        return candidateTimes;
    }

    private List<TravelSegment> createSegments(List<TrainPlan> trainPlans, List<LocalTime> candidateTimes) {
        TrainPlan prev = trainPlans.getFirst();
        List<TravelSegment> travelSegments = new ArrayList<>();

        for (TrainPlan curr : trainPlans) {
            List<LocalDateTime> times = new ArrayList<>();

            LocalDate date = prev.getArrivalTime().toLocalDate();

            LocalDateTime earliestStartTime = prev.getArrivalTime();
            LocalDateTime latestEndTime = curr.getDepartureTime();

            LocalDate endThresholdDate = latestEndTime.toLocalDate().plusDays(1);
            while (date.isBefore(endThresholdDate)) {
                for (LocalTime time : candidateTimes) {
                    LocalDateTime startPlanTime = LocalDateTime.of(date, time);
                    LocalDateTime endPlanTime = LocalDateTime.of(date, time.plusHours(2));

                    if (startPlanTime.isBefore(earliestStartTime)) {
                        continue;
                    }
                    if (endPlanTime.isAfter(latestEndTime)) {
                        break;
                    }
                    times.add(startPlanTime);
                }
                date = date.plusDays(1);
            }
            if (times.isEmpty()) {
                continue;
            }
            Station startStation = prev.getArrivalStation();
            Station endStation = prev.getDepartureStation();

            travelSegments.add(new TravelSegment(startStation, endStation, times, new ArrayList<>()));
        }
        return travelSegments;
    }

    private record TravelSegment(
            Station startStation,
            Station endStation,
            List<LocalDateTime> times,
            List<VPlace> places
    ) {}
}
