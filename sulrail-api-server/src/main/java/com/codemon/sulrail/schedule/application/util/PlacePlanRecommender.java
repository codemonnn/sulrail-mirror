package com.codemon.sulrail.schedule.application.util;

import com.codemon.sulrail.schedule.application.option.TravelTheme;
import com.codemon.sulrail.schedule.domain.TrainPlan;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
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
}
