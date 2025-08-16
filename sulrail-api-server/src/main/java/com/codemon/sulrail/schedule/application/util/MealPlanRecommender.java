package com.codemon.sulrail.schedule.application.util;


import com.codemon.sulrail.infra.ai.application.AiService;
import com.codemon.sulrail.infra.ai.application.command.RecommendMealPlanCommand;
import com.codemon.sulrail.infra.ai.application.result.RecommendMealPlanResult;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.place.persistence.VPlaceRepository;
import com.codemon.sulrail.place.persistence.po.SearchVPlaceCommand;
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
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class MealPlanRecommender {
    private static final List<LocalTime> CANDIDATE_TIMES = List.of(LocalTime.of(12,0), LocalTime.of(18,0));
    private static final String FIRST_CATEGORY = "음식점";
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

        // 추천 음식점 후보 채우기
        fillCandidatePlaces(conceptVector, travelSegments);

        // ai 추천
        List<RecommendedPlacePlan> recommendedMealPlans = getAiRecommendation(concept, travelSegments);

        // 플레이스가 존재하는지 검증
        List<RecommendedPlacePlan> validatedRecommendedPlacePlans = validateRecommendedPlacePlan(recommendedMealPlans);

        return validatedRecommendedPlacePlans;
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
                            new PlanPoint(null, blankStart.latitude(), blankStart.longitude()),
                            new PlanPoint(null, blankEnd.latitude(), blankEnd.longitude()),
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

    private void fillCandidatePlaces(List<Float> conceptVector, List<TravelSegment> travelSegments) {
        for (TravelSegment segment : travelSegments) {
            int limit = LIMIT / 2;

            for (PlanPoint point : List.of(segment.start, segment.end)) {
                SearchVPlaceCommand searchCommand = SearchVPlaceCommand.builder()
                        .textVector(conceptVector)
                        .geoInfo(point.latitude, point.longitude, THRESHOLD_DISTANCE)
                        .firstCategory(FIRST_CATEGORY)
                        .isRandom(true)
                        .threshold(THRESHOLD_SIMILARITY)
                        .limit(limit)
                        .build();
                List<VPlace> vPlaces = vPlaceRepository.search(searchCommand);
                segment.places.addAll(vPlaces);
            }
        }
    }

    private List<RecommendedPlacePlan> getAiRecommendation(String concept, List<TravelSegment> travelSegments) {
        RecommendMealPlanCommand.RecommendMealPlanCommandBuilder commandBuilder = RecommendMealPlanCommand.builder();

        commandBuilder.concept(concept);
        travelSegments.forEach(t ->
                commandBuilder.addTravelSegment(
                        t.time,
                        t.start.latitude,
                        t.start.longitude,
                        t.end.latitude,
                        t.end.longitude,
                        t.places
                )
        );

        RecommendMealPlanResult aiResult = aiService.recommendMealPlan(commandBuilder.build());

        List<RecommendedPlacePlan> recommendedPlacePlans = new ArrayList<>();
        aiResult.getRecommendations().forEach(r -> {
            recommendedPlacePlans.add(new RecommendedPlacePlan(
                    r.getPlaceId(),
                    r.getTime().toLocalDate(),
                    r.getTime().toLocalTime()
            ));
        });

        return recommendedPlacePlans;
    }

    private List<RecommendedPlacePlan> validateRecommendedPlacePlan(List<RecommendedPlacePlan> recommendedPlacePlans) {
        Set<Long> validIds = placeRepository.findAllById(
                        recommendedPlacePlans.stream()
                                .map(RecommendedPlacePlan::placeId)
                                .toList()
                ).stream()
                .map(Place::getId)
                .collect(Collectors.toSet());

        return recommendedPlacePlans.stream()
                .filter(plan -> validIds.contains(plan.placeId()))
                .toList();
    }

    private record PlanPoint(
            LocalDateTime time,
            double latitude,
            double longitude
    ) {}

    private record TravelSegment(
            PlanPoint start,
            PlanPoint end,
            LocalDateTime time,
            List<VPlace> places
    ) {}
}
