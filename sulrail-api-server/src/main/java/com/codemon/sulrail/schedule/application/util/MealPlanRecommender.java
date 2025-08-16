package com.codemon.sulrail.schedule.application.util;


import com.codemon.sulrail.infra.ai.application.AiService;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.place.persistence.VPlaceRepository;
import com.codemon.sulrail.place.persistence.po.VPlace;
import com.codemon.sulrail.schedule.domain.PlacePlan;
import com.codemon.sulrail.schedule.domain.Plan;
import com.codemon.sulrail.schedule.domain.TrainPlan;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class MealPlanRecommender {
    private static final List<LocalTime> CANDIDATE_TIMES = List.of(LocalTime.of(12,0), LocalTime.of(18,0));
    private static final float THRESHOLD_SIMILARITY = 0.7f;
    private static final float THRESHOLD_DISTANCE = 1500.0f;
    private static final int LIMIT = 20;

    private final PlaceRepository placeRepository;
    private final VPlaceRepository vPlaceRepository;
    private final AiService aiService;

    public List<RecommendedPlacePlan> recommendMealPlan(
            String concept,
            List<Float> conceptVector,
            List<Plan> plans
    ) {
        // 플랜 간 TravelSegment 생성
        List<TravelSegment> travelSegments = createSegments(plans);

        return null;
    }

    private List<TravelSegment> createSegments(List<Plan> plans) {
        List<TravelSegment> travelSegments = new ArrayList<>();

        Plan prev = plans.getFirst();
        for (Plan curr : plans) {
            PlanPoint blankStart = getEndPoint(prev);
            PlanPoint blankEnd = getStartPoint(curr);

            LocalDate date = blankStart.time().toLocalDate();
            LocalDate endThreshold = blankEnd.time().toLocalDate().plusDays(1);
            while (date.isBefore(endThreshold)) {
                for (LocalTime candidate : CANDIDATE_TIMES) {
                    LocalDateTime candidateTime = LocalDateTime.of(date, candidate);

                    if (candidateTime.isBefore(blankStart.time()) || candidateTime.isAfter(blankEnd.time())) {
                        continue;
                    }

                    travelSegments.add(new TravelSegment(
                            blankStart.latitude(),
                            blankStart.longitude(),
                            blankEnd.latitude(),
                            blankEnd.longitude(),
                            candidateTime,
                            new ArrayList<>()
                    ));
                }
                date = date.plusDays(1);
            }
            prev = curr;
        }
        return travelSegments;
    }

    private PlanPoint getEndPoint(Plan plan) {
        if (plan instanceof TrainPlan t) {
            return new PlanPoint(
                    t.getArrivalTime(),
                    t.getArrivalStation().getLatitude(),
                    t.getArrivalStation().getLongitude()
            );
        } else if (plan instanceof PlacePlan p) {
            return new PlanPoint(
                    p.getDate().atTime(p.getStartTime()).plusHours(2),
                    p.getPlace().getLatitude(),
                    p.getPlace().getLongitude()
            );
        }
        throw new IllegalArgumentException("Unsupported Plan type: " + plan.getClass());
    }

    private PlanPoint getStartPoint(Plan plan) {
        if (plan instanceof TrainPlan t) {
            return new PlanPoint(
                    t.getDepartureTime(),
                    t.getDepartureStation().getLatitude(),
                    t.getDepartureStation().getLongitude()
            );
        } else if (plan instanceof PlacePlan p) {
            return new PlanPoint(
                    p.getDate().atTime(p.getStartTime()),
                    p.getPlace().getLatitude(),
                    p.getPlace().getLongitude()
            );
        }
        throw new IllegalArgumentException("Unsupported Plan type: " + plan.getClass());
    }

    private record PlanPoint(
            LocalDateTime time,
            double latitude,
            double longitude
    ) {}

    private record TravelSegment(
            Double startLatitude,
            Double startLongitude,
            Double endLatitude,
            Double endLongitude,
            LocalDateTime time,
            List<VPlace> places
    ) {}
}
