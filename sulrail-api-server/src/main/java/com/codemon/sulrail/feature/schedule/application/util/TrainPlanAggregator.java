package com.codemon.sulrail.feature.schedule.application.util;

import com.codemon.sulrail.external.ai.application.AiService;
import com.codemon.sulrail.external.ai.application.command.RecommendStationCommand;
import com.codemon.sulrail.external.ai.application.result.RecommendStationResult;
import com.codemon.sulrail.feature.region.domain.Region;
import com.codemon.sulrail.feature.train.application.TrainApiService;
import com.codemon.sulrail.feature.train.application.command.GetTrainRoutesCommand;
import com.codemon.sulrail.feature.train.application.result.TrainRouteResult;
import com.codemon.sulrail.feature.train.domain.Station;
import com.codemon.sulrail.feature.train.domain.StationAdjacency;
import com.codemon.sulrail.feature.train.persistence.StationAdjacencyRepository;
import com.codemon.sulrail.feature.train.persistence.StationRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class TrainPlanAggregator {
    private static final LocalTime START_TIME = LocalTime.of(9, 0);
    private static final LocalTime END_TIME = LocalTime.of(19, 0);

    private final StationAdjacencyRepository stationAdjacencyRepository;
    private final StationRepository stationRepository;

    private final TrainApiService trainApiService;
    private final AiService aiService;


    public List<TrainRoute> calcTrainRoutes(String concept, LocalDate start, LocalDate end, List<String> regionCodes) {
        // 각 지역에 속해 있거나 가장 가까운 기차역 정보를 로드
        Map<String, List<Station>> regionToStations = createRegionToStations(regionCodes);

        // OPEN AI 로 방문 기차역 추천
        Map<String, Station> recommendedStations = getRecommendedStations(concept, regionCodes, regionToStations);

        // 각 지역에서 다음 지역으로 이동하기 위하여 최적화된 기차역간 이동정보 생성
        List<List<StationPair>> stationPairsList = createStationPairsList(regionCodes, regionToStations, recommendedStations);
        
        // 경로 후보 생성 TrainRoutePair(ktx 운행정보, 일반열차 운행정보)
        List<TrainRoutePair> candidateRoutes = getCandidateRoutes(stationPairsList, start, end);

        // 경로 선택
        List<TrainRoute> selectedTrainRoutes = selectOptimalRoutes(candidateRoutes);

        return selectedTrainRoutes;
    }

    private List<TrainRoute> selectOptimalRoutes(List<TrainRoutePair> candidateRoutes) {
        int n = candidateRoutes.size();
        long INF = Long.MAX_VALUE >> 1;
        long[][] dp = new long[n][3];
        boolean[][] ktx = new boolean[n][3];

        for (int i = 0; i < n; i++) {
            Arrays.fill(dp[i], INF);
        }

        if (candidateRoutes.getFirst().general != null) {
            dp[0][0] = candidateRoutes.getFirst().general.sectionTime();
            ktx[0][0] = false;
        }
        if (candidateRoutes.getFirst().ktx != null) {
            dp[0][1] = candidateRoutes.getFirst().ktx.sectionTime();
            ktx[0][1] = true;
        }

        for (int i = 1; i < n; i++) {
            for (int k = 0; k < 3; k++) {
                if (candidateRoutes.get(i).general != null && dp[i-1][k] != INF) {
                    long cost = dp[i-1][k] + candidateRoutes.get(i).general.sectionTime();
                    if (cost < dp[i][k]) {
                        dp[i][k] = cost;
                        ktx[i][k] = false;
                    }
                }

                if (k > 0 && candidateRoutes.get(i).ktx != null && dp[i-1][k-1] != INF) {
                    long cost = dp[i-1][k-1] + candidateRoutes.get(i).ktx.sectionTime();
                    if (cost < dp[i][k]) {
                        dp[i][k] = cost;
                        ktx[i][k] = true;
                    }
                }
            }
        }

        long minCost = INF;
        int minKtxUsed = 0;
        for (int i = 0; i < 3; i++) {
            if (dp[n-1][i] < minCost) {
                minCost = dp[n-1][i];
                minKtxUsed = i;
            }
        }

        List<TrainRoute> result = new ArrayList<>();
        int usedKtx = minKtxUsed;
        for (int i = n-1; i >= 0; i--) {
            if (ktx[i][usedKtx]) {
                result.add(candidateRoutes.get(i).ktx);
                usedKtx--;
            } else {
                result.add(candidateRoutes.get(i).general);
            }
        }

        return result.reversed();
    }


    private List<TrainRoutePair> getCandidateRoutes(List<List<StationPair>> stationPairsList, LocalDate startDate, LocalDate endDate) {
        int n = stationPairsList.size();
        LocalDateTime start = startDate.atTime(START_TIME);
        LocalDateTime end = endDate.atTime(END_TIME);

        long totalMinute = Duration.between(start, end).toMinutes();
        double ratio = 1.0 / (n - 1);

        LocalDateTime curr = start;
        List<TrainRoutePair> candidateRoutes = new ArrayList<>();
        for (List<StationPair> stationPairs : stationPairsList) {
            boolean useFilter = true;
            LocalDateTime startThreshold = LocalDateTime.MIN;
            for (StationPair stationPair : stationPairs) {
                Station dep = stationPair.dep;
                Station arr = stationPair.arr;

                List<TrainRoute> trainRoutes = getRoutes(dep.getCode(), arr.getCode(), curr.toLocalDate(), startThreshold, useFilter);
                if (trainRoutes.isEmpty()) {
                    trainRoutes = getRoutes(dep.getCode(), arr.getCode(), curr.toLocalDate().plusDays(1), startThreshold, useFilter);
                }
                useFilter = false;

                final LocalDateTime referenceTime = curr;
                trainRoutes.sort(Comparator.comparing(r ->
                        Math.abs(Duration.between(r.depPlanTime(), referenceTime).toMinutes()))
                );

                if (!candidateRoutes.isEmpty()) {
                    startThreshold = candidateRoutes.getLast().getMaxArrTime();
                }

                // 계산의 편의를 위해 직전 ktx, 일반 열차의 도착시간보다 이후의 기차만 선택되도록 강제합니다
                TrainRoute ktx = null;
                TrainRoute general = null;
                for (TrainRoute trainRoute : trainRoutes) {
                    if (startThreshold.isAfter(trainRoute.depPlanTime())) {
                        continue;
                    }

                    if (isKtx(trainRoute.trainGradeName()) && ktx == null) {
                        ktx = trainRoute;
                    } else if (general == null) {
                        general = trainRoute;
                    }

                    if (ktx != null && general != null) {
                        break;
                    }
                }
                candidateRoutes.add(new TrainRoutePair(ktx, general));
            }
            curr = curr.plusMinutes((long) (totalMinute * ratio));
        }
        return candidateRoutes;
    }



    private boolean isKtx(String trainGradeName) {
        return trainGradeName.toLowerCase().contains("ktx");
    }

    private List<TrainRoute> getRoutes(String depStationCode, String arrStationCode, LocalDate date, LocalDateTime threshold, boolean useFilter) {
        GetTrainRoutesCommand command = new GetTrainRoutesCommand(
                depStationCode,
                arrStationCode,
                date,
                999,
                null,
                null
        );
        TrainRouteResult trainRouteResult = trainApiService.getTrainRoutes(command);
        Stream<TrainRoute> routeStream = trainRouteResult.routes().stream()
                .map(r -> TrainRoute.of(r, depStationCode, arrStationCode))
                .filter(r -> threshold.isBefore(r.depPlanTime()));

        if (useFilter) {
            routeStream = routeStream.filter(this::routeFilter);
        }

        return routeStream.collect(Collectors.toList());
    }

    private boolean routeFilter(TrainRoute trainRoute) {
        List<TimePair> allowDepTimes = List.of(
                new TimePair(LocalTime.of(13, 30), LocalTime.of(14,0)),
                new TimePair(LocalTime.of(19, 30), LocalTime.of(20, 30))
        );
        List<TimePair> allowArrTimes = List.of(
                new TimePair(LocalTime.of(10, 30), LocalTime.of(11, 30)),
                new TimePair(LocalTime.of(16, 30), LocalTime.of(17, 30))
        );

        LocalTime depTime = trainRoute.depPlanTime().toLocalTime();
        LocalTime arrTime = trainRoute.arrPlanTime().toLocalTime();

        for (TimePair timePair : allowDepTimes) {
            if (timePair.inRange(depTime)) {
                return true;
            }
        }
        for (TimePair timePair : allowArrTimes) {
            if (timePair.inRange(arrTime)) {
                return true;
            }
        }
        return false;
    }

    private record TimePair(
            LocalTime start,
            LocalTime end
    ) {
        boolean inRange(LocalTime target) {
            return !target.isBefore(start) && !target.isAfter(end);
        }
    }

    private record TrainRoutePair(
            TrainRoute ktx,
            TrainRoute general
    ) {
        LocalDateTime getMaxArrTime() {
            return Stream.of(ktx, general)
                    .filter(Objects::nonNull)
                    .map(TrainRoute::arrPlanTime)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);
        }
    }

    private List<List<StationPair>> createStationPairsList(
            List<String> regionCodes,
            Map<String, List<Station>> regionToStations,
            Map<String, Station> recommendedStations
    ) {
        List<List<StationPair>> stationPairsList = new ArrayList<>();

        for (int nextRegionIdx = 1; nextRegionIdx < regionCodes.size(); nextRegionIdx++) {
            String currRegionCode = regionCodes.get(nextRegionIdx - 1);
            String nextRegionCode = regionCodes.get(nextRegionIdx);

            List<Station> currStations = regionToStations.get(currRegionCode);
            List<Station> nextStations = regionToStations.get(nextRegionCode);
            Station recommendedArrStation = recommendedStations.get(nextRegionCode);

            List<StationPair> stationPairs = getBestStationPairs(currStations, nextStations, recommendedArrStation);

            stationPairsList.add(stationPairs);
        }

        return stationPairsList;
    }

    private List<StationPair> getBestStationPairs(
            List<Station> currStations,
            List<Station> nextStations,
            Station recommendedArrStation
    ) {
        Station depStation = null;
        Station arrStation = null;

        String transCode = null;

        long minSectionTime = StationAdjacency.INF;

        // 추천된 도착 역이 있고, 갈 수 있는 출발 역이 있다면 확정
        if (recommendedArrStation != null) {
            for (Station depCandidate : currStations) {
                StationAdjacency depAdj = stationAdjacencyRepository.findById(depCandidate.getCode())
                        .orElse(new StationAdjacency(depCandidate.getCode()));
                StationAdjacency.Info info = depAdj.getInfos().get(recommendedArrStation.getCode());

                if (info == null || !info.isMovable()) {
                    continue;
                }
                if (minSectionTime > info.minimumSectionTime()) {
                    minSectionTime = info.minimumSectionTime();
                    depStation = depCandidate;
                    transCode = info.transitStationCode();
                }
            }

            // 출발 가능한 역이 있다면 추천 도착 역을 확정
            if (depStation != null) {
                arrStation = recommendedArrStation;
            }
        }

        // 추천된 도착 역이 불가능하다면, 직접 가장 빠른 역 추천
        if (depStation == null) {
            for (Station depCandidate : currStations) {
                for (Station arrCandidate : nextStations) {
                    StationAdjacency depAdj = stationAdjacencyRepository.findById(depCandidate.getCode())
                            .orElse(new StationAdjacency(arrCandidate.getCode()));
                    StationAdjacency.Info info = depAdj.getInfos().get(arrCandidate.getCode());

                    // 정보가 없거나 갈 수 없는 경우 제외
                    if (info == null || !info.isMovable()) {
                        continue;
                    }

                    if (minSectionTime > info.minimumSectionTime()) {
                        minSectionTime = info.minimumSectionTime();
                        depStation = depCandidate;
                        transCode = info.transitStationCode();
                    }
                }
            }
        }

        List<StationPair> stationPairs = new ArrayList<>();
        if (depStation != null) {
            if (transCode == null) {
                stationPairs.add(new StationPair(depStation, arrStation));
            } else {
                // TODO: 커스텀 예외
                Station transStation = stationRepository.findByCode(transCode)
                        .orElseThrow(() -> new RuntimeException("경유 기차역을 찾을 수 없습니다"));
                stationPairs.add(new StationPair(depStation, transStation));
                stationPairs.add(new StationPair(transStation, arrStation));
            }
        }

        return stationPairs;
    }

    private record StationPair(
            Station dep,
            Station arr
    ) {}



    private Map<String, List<Station>> createRegionToStations(List<String> regionCodes) {
        Map<String, List<Station>> regionToStationMap = new HashMap<>();
        for (String regionCode : regionCodes) {
            List<Station> stations = stationRepository.findAllByRegionCode(regionCode);
            if (stations.isEmpty()) {
                Station station = stationRepository.findNearestByRegionCode(regionCode);
                regionToStationMap.put(regionCode, List.of(station));
            } else {
                regionToStationMap.put(regionCode, stations);
            }
        }

        return regionToStationMap;
    }

    private Map<String, Station> getRecommendedStations(String concept, List<String> regionCodes, Map<String, List<Station>> regionToStations) {
        RecommendStationCommand.RecommendStationCommandBuilder rsCommandBuilder = RecommendStationCommand.builder()
                .concept(concept);

        regionCodes.forEach(regionCode -> {
            List<Station> stations = regionToStations.get(regionCode);
            Region region = stations.getFirst().getRegion();
            String regionName = region.getCode().length() < 3
                    ? region.getSdName()
                    : region.getSggName();
            rsCommandBuilder.addRegion(regionCode, regionName, stations);
        });

        RecommendStationCommand rsCommand = rsCommandBuilder.build();
        RecommendStationResult rsResult = aiService.recommendStation(rsCommand);

        // 지역 별 추천 기차역 변환, 요청에 맞지 않는 OPEN AI의 반환 값은 제외
        Map<String, Station> recommendedStations = new HashMap<>();
        regionCodes.forEach(regionCode -> recommendedStations.put(regionCode, null));

        rsResult.getRecommendations().forEach(r -> {
            if (!regionCodes.contains(r.getRegionCode())) {
                return;
            }
            Station station = regionToStations.get(r.getRegionCode()).stream()
                    .filter(s->s.getCode().equals(r.getStationCode()))
                    .findFirst()
                    .orElse(null);
            recommendedStations.put(r.getRegionCode(), station);
        });

        return recommendedStations;
    }
}
