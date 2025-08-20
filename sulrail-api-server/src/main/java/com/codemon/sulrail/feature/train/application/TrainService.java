package com.codemon.sulrail.feature.train.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.schedule.domain.CustomPlan;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import com.codemon.sulrail.feature.schedule.domain.TrainPlan;
import com.codemon.sulrail.feature.train.application.command.GetTrainRoutesCommand;
import com.codemon.sulrail.feature.train.application.command.RecommendTrainCommand;
import com.codemon.sulrail.feature.train.application.result.AllStationResult;
import com.codemon.sulrail.feature.train.application.result.RecommendTrainResult;
import com.codemon.sulrail.feature.train.application.result.TrainRouteResult;
import com.codemon.sulrail.feature.train.domain.Station;
import com.codemon.sulrail.feature.train.persistence.StationRepository;
import com.codemon.sulrail.feature.train.persistence.TrainRecommendRepository;
import com.codemon.sulrail.feature.train.domain.TrainRecommendationReason;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class TrainService {
    private static final int DEP_STATION_CANDIDATES = 3;
    private static final int ARR_STATION_CANDIDATES = 3;

    private final StationRepository stationRepository;
    private final TrainRecommendRepository trainRecommendRepository;
    private final TrainApiService trainApiService;

    public RecommendTrainResult recommendTrain(RecommendTrainCommand command) {
        Plan currPlan = trainRecommendRepository.findPlanById(command.planId());
        if (currPlan == null) throw new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID);

        Place depPlace = trainRecommendRepository.findPlaceByBasePlanId(currPlan.getId());
        if (depPlace == null) throw new SulrailException(ScheduleErrorCode.NOT_FOUND_PLACE_ID);

        List<Station> depStations = findNearestStations(depPlace.getLatitude(), depPlace.getLongitude(), DEP_STATION_CANDIDATES);
        if (depStations.isEmpty()) return RecommendTrainResult.of(currPlan.getId(), Collections.emptyList());
        Station closestDep = depStations.get(0);

        Long scheduleId = currPlan.getSchedule().getId();
        double currSeq = currPlan.getSequence();

        Plan nextPlan = trainRecommendRepository
                .findFirstByScheduleIdAndSequenceGreaterThanOrderBySequenceAsc(scheduleId, currSeq);
        if (nextPlan == null) {
            nextPlan = trainRecommendRepository.findFirstByScheduleIdOrderBySequenceAsc(scheduleId);
        }
        if (nextPlan == null) return RecommendTrainResult.of(currPlan.getId(), Collections.emptyList());

        AnchorLocation arrAnchor = resolveAnchorLocation(nextPlan);
        if (arrAnchor == null) return RecommendTrainResult.of(currPlan.getId(), Collections.emptyList());

        List<Station> arrStations = findNearestStations(arrAnchor.latitude, arrAnchor.longitude, ARR_STATION_CANDIDATES);
        if (arrStations.isEmpty()) return RecommendTrainResult.of(currPlan.getId(), Collections.emptyList());
        Station closestArr = arrStations.get(0);

        LocalDateTime windowStart = combine(currPlan.getDate(), currPlan.getStartTime());
        LocalDateTime windowEnd   = combine(nextPlan.getDate(), nextPlan.getStartTime());
        if (windowStart == null || windowEnd == null) return RecommendTrainResult.of(currPlan.getId(), Collections.emptyList());
        if (windowEnd.isBefore(windowStart)) {
            windowEnd = windowEnd.plusDays(1);
        }

        LocalDate startDate = windowStart.toLocalDate();
        LocalDate endDate   = windowEnd.toLocalDate();

        List<TrainCandidate> candidates = new ArrayList<>();
        for (Station depStation : depStations) {
            for (Station arrStation : arrStations) {
                for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
                    List<TrainRouteResult.Route> routes = fetchAllRoutes(depStation, arrStation, d);
                    for (TrainRouteResult.Route route : routes) {
                        candidates.add(new TrainCandidate(depStation, arrStation, route));
                    }
                }
            }
        }
        if (candidates.isEmpty()) return RecommendTrainResult.of(currPlan.getId(), Collections.emptyList());

        LocalDateTime primaryDepCut  = windowStart.plusHours(2);
        LocalDateTime fallbackDepCut = windowStart;

        List<TrainCandidate> filteredPrimary = filterByWindow(candidates, primaryDepCut, windowEnd);
        List<TrainCandidate> filtered = filteredPrimary.isEmpty()
                ? filterByWindow(candidates, fallbackDepCut, windowEnd)
                : filteredPrimary;

        if (filtered.isEmpty()) return RecommendTrainResult.of(currPlan.getId(), Collections.emptyList());

        List<TrainCandidate> picked = filtered.stream()
                .sorted(Comparator
                        .comparing((TrainCandidate c) -> c.route().depPlanTime())
                        .thenComparing(c -> c.route().arrPlanTime()))
                .limit(3)
                .toList();
        if (picked.isEmpty()) return RecommendTrainResult.of(currPlan.getId(), Collections.emptyList());

        Set<TrainRecommendationReason> usedReasons = new HashSet<>();
        List<RecommendTrainResult.RecommendResult> recommends = new ArrayList<>();
        for (int i = 0; i < picked.size(); i++) {
            TrainCandidate c = picked.get(i);
            String reason = pickReason(c, i, closestDep, closestArr, usedReasons);

            recommends.add(
                    RecommendTrainResult.RecommendResult.of(
                            RecommendTrainResult.DepStationResult.of(
                                    c.dep().getId(),
                                    c.dep().getName(),
                                    c.dep().getCode(),
                                    c.dep().getLatitude(),
                                    c.dep().getLongitude()
                            ),
                            RecommendTrainResult.ArrStationResult.of(
                                    c.arr().getId(),
                                    c.arr().getName(),
                                    c.arr().getCode(),
                                    c.arr().getLatitude(),
                                    c.arr().getLongitude()
                            ),
                            RecommendTrainResult.TrainResult.of(
                                    c.route().trainNo(),
                                    c.route().trainGradeName(),
                                    c.route().depPlanTime(),
                                    c.route().arrPlanTime(),
                                    reason
                            )
                    )
            );
        }

        return RecommendTrainResult.of(currPlan.getId(), recommends);
    }

    private AnchorLocation resolveAnchorLocation(Plan plan) {
        Place place = trainRecommendRepository.findPlaceByBasePlanId(plan.getId());
        if (place != null) {
            return new AnchorLocation(
                    place.getName(),
                    place.getLatitude(),
                    place.getLongitude()
            );
        }

        if (plan instanceof TrainPlan tp && tp.getDepartureStation() != null) {
            return new AnchorLocation(
                    tp.getDepartureStation().getName(),
                    tp.getDepartureStation().getLatitude(),
                    tp.getDepartureStation().getLongitude()
            );
        }

        if (plan instanceof CustomPlan) {
            return null;
        }
        return null;
    }

    private List<TrainCandidate> filterByWindow(List<TrainCandidate> candidates,
                                                LocalDateTime depCut,
                                                LocalDateTime windowEnd) {
        return candidates.stream()
                .filter(c -> c.route().depPlanTime() != null && c.route().arrPlanTime() != null
                        && !c.route().depPlanTime().isBefore(depCut)
                        && !c.route().arrPlanTime().isAfter(windowEnd)
                )
                .toList();
    }

    /**
     * 기차 추천 우선순위:
     *  1) 출발역이 가장 가까운 출발역이 아니면 → USE_NEARBY_DEPART (항상 즉시 반환, 중복 억제 안 함)
     *  2) 가장 빨리 도착하는 기차면 → FASTEST (중복 억제)
     *  3) 출발/도착이 가장 가까운 역이면 → NEAREST_DEPART / NEAREST_ARRIVE (중복 억제)
     *  4) 그 외 → DEFAULT_FAST
     */
    private String pickReason(TrainCandidate c,
                              int index,
                              Station closestDep,
                              Station closestArr,
                              Set<TrainRecommendationReason> usedReasons) {

        boolean isNotClosestDepart = !c.dep().getId().equals(closestDep.getId());

        if (isNotClosestDepart) {
            return TrainRecommendationReason.USE_NEARBY_DEPART.getMessage();
        }

        if (index == 0 && usedReasons.add(TrainRecommendationReason.FASTEST)) {
            return TrainRecommendationReason.FASTEST.getMessage();
        }

        if (!isNotClosestDepart && usedReasons.add(TrainRecommendationReason.NEAREST_DEPART)) {
            return TrainRecommendationReason.NEAREST_DEPART.getMessage();
        }
        if (c.arr().getId().equals(closestArr.getId())
                && usedReasons.add(TrainRecommendationReason.NEAREST_ARRIVE)) {
            return TrainRecommendationReason.NEAREST_ARRIVE.getMessage();
        }

        usedReasons.add(TrainRecommendationReason.DEFAULT_FAST);
        return TrainRecommendationReason.DEFAULT_FAST.getMessage();
    }

    private List<Station> findNearestStations(double lat, double lng, int limit) {
        List<Station> all = stationRepository.findAll();
        return all.stream()
                .sorted(Comparator.comparingDouble(
                        s -> getDistance(lat, lng, s.getLatitude(), s.getLongitude())))
                .limit(limit)
                .toList();
    }

    private double getDistance(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0; // km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private LocalDateTime combine(LocalDate date, LocalTime time) {
        if (date == null || time == null) return null;
        return LocalDateTime.of(date, time);
    }

    private List<TrainRouteResult.Route> fetchAllRoutes(Station depStation, Station arrStation, LocalDate depDate) {
        List<TrainRouteResult.Route> collected = new ArrayList<>();
        final int size = 100;

        LocalDateTime lastDepPlanTime = null;
        Integer lastTrainNo = null;

        while (true) {
            TrainRouteResult res = trainApiService.getTrainRoutes(
                    new GetTrainRoutesCommand(
                            depStation.getCode(),
                            arrStation.getCode(),
                            depDate,
                            size,
                            lastDepPlanTime,
                            lastTrainNo
                    )
            );

            List<TrainRouteResult.Route> batch = res.routes();
            if (batch == null || batch.isEmpty()) break;

            collected.addAll(batch);

            if (!res.hasNext()) break;

            TrainRouteResult.Route tail = batch.get(batch.size() - 1);
            lastDepPlanTime = tail.depPlanTime();
            lastTrainNo     = tail.trainNo();
        }
        return collected;
    }

    private record TrainCandidate(Station dep, Station arr, TrainRouteResult.Route route) {}

    private record AnchorLocation(String name, Double latitude, Double longitude) {}

    public AllStationResult getAllStations() {
        List<Station> stations = stationRepository.findAll();
        List<AllStationResult.StationResult> stationResults = stations.stream()
                .map(AllStationResult.StationResult::from)
                .toList();
        return new AllStationResult(stationResults);
    }
}
