package com.codemon.sulrail.schedule.application.util;

import com.codemon.sulrail.infra.ai.application.AiService;
import com.codemon.sulrail.infra.ai.application.command.RecommendPlacePlanCommand;
import com.codemon.sulrail.infra.ai.application.result.RecommendPlacePlanResult;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.place.persistence.VPlaceRepository;
import com.codemon.sulrail.place.persistence.po.SearchVPlaceCommand;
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
import java.util.Set;
import java.util.stream.Collectors;


@Component
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class PlacePlanRecommender {
    private static final List<LocalTime> CANDIDATE_TIMES = List.of(LocalTime.of(13,30), LocalTime.of(19,30));
    private static final List<LocalTime> CANDIDATE_TIMES_EXTENDS = List.of(LocalTime.of(10,0), LocalTime.of(15,30));
    private static final float THRESHOLD_SIMILARITY = 0.7f;
    private static final float THRESHOLD_DISTANCE = 15000.0f;
    private static final int LIMIT = 20;
    private static final List<String> COMMON_FIRST_CATEGORIES = List.of("명소", "가게");
    private static final int COMMON_PLACE_LIMIT = 5;

    private final PlaceRepository placeRepository;
    private final VPlaceRepository vPlaceRepository;
    private final AiService aiService;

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

        // 추천 플레이스 후보 채우기
        fillCandidatePlaces(conceptVector, travelSegments, travelTheme);

        // ai 추천
        List<RecommendedPlacePlan> recommendedPlacePlans = getAiRecommendations(concept, travelSegments);

        // 플레이스가 존재하는지 검증
        List<RecommendedPlacePlan> validatedRecommendedPlacePlans = validateRecommendedPlacePlan(recommendedPlacePlans);

        return validatedRecommendedPlacePlans;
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
            if (!times.isEmpty()) {
                Station startStation = prev.getArrivalStation();
                Station endStation = curr.getDepartureStation();
                travelSegments.add(new TravelSegment(startStation, endStation, times, new ArrayList<>()));
            }
            prev = curr;
        }
        return travelSegments;
    }

    private void fillCandidatePlaces(List<Float> conceptVector, List<TravelSegment> travelSegments, TravelTheme travelTheme) {
        for (TravelSegment segment : travelSegments) {
            int limit = (int) Math.ceil((float) LIMIT / travelTheme.getCategories().size());

            List<Station> stations;
            if (segment.startStation.getId().equals(segment.endStation.getId())) {
                stations = List.of(segment.startStation);
            } else {
                stations = List.of(segment.startStation, segment.endStation);
            }

            for (Station station : stations) {
                double latitude = station.getLatitude();
                double longitude = station.getLongitude();
                travelTheme.getCategories().forEach(category -> {
                    SearchVPlaceCommand searchCommand = SearchVPlaceCommand.builder()
                            .textVector(conceptVector)
                            .geoInfo(latitude, longitude, THRESHOLD_DISTANCE)
                            .firstCategory(category.first())
                            .secondCategories(category.seconds())
                            .isRandom(true)
                            .threshold(THRESHOLD_SIMILARITY)
                            .limit(limit / stations.size())
                            .build();
                    List<VPlace> vPlaces = vPlaceRepository.search(searchCommand);
                    segment.places.addAll(vPlaces);
                });

                // 공통 후보 플레이스
                for (String firstCategory : COMMON_FIRST_CATEGORIES) {
                    SearchVPlaceCommand searchCommand = SearchVPlaceCommand.builder()
                            .textVector(conceptVector)
                            .geoInfo(latitude, longitude, THRESHOLD_DISTANCE)
                            .firstCategory(firstCategory)
                            .isRandom(true)
                            .threshold(THRESHOLD_SIMILARITY)
                            .limit(COMMON_PLACE_LIMIT)
                            .build();
                    List<VPlace> vPlaces = vPlaceRepository.search(searchCommand);
                    segment.places.addAll(vPlaces);
                }
            }

            Collections.shuffle(segment.places);
        }
    }

    private List<RecommendedPlacePlan> getAiRecommendations(String concept, List<TravelSegment> travelSegments) {
        RecommendPlacePlanCommand.RecommendPlacePlanCommandBuilder commandBuilder = RecommendPlacePlanCommand.builder();

        commandBuilder.concept(concept);
        travelSegments.forEach(t -> commandBuilder.addTravelSegment(t.startStation, t.endStation, t.times, t.places));

        RecommendPlacePlanResult aiResult = aiService.recommendPlacePlan(commandBuilder.build());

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

    private record TravelSegment(
            Station startStation,
            Station endStation,
            List<LocalDateTime> times,
            List<VPlace> places
    ) {}
}
