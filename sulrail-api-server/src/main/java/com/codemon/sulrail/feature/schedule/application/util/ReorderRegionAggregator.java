package com.codemon.sulrail.feature.schedule.application.util;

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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ReorderRegionAggregator {
    private final StationRepository stationRepository;
    private final StationAdjacencyRepository stationAdjacencyRepository;
    private final TrainApiService trainApiService;

    public List<String> reorderRegionCodes(List<String> regionCodes) {
        // 중복 regionCode 를 다르게 식별하기 위하여 식별 정보 추가
        List<String> taggedRegionCodes = new ArrayList<>();
        for (char key = 0; key < regionCodes.size(); key++) {
            taggedRegionCodes.add(regionCodes.get(key) + Character.toString(key));
        }

        // 각 지역에 속해 있거나 가장 가까운 기차역 정보를 로드
        Map<String, List<Station>> regionToStationMap = createRegionToStations(taggedRegionCodes);

        // 기차역 간 최소 소요시간 맵 생성
        List<Station> stations = regionToStationMap.values().stream().flatMap(List::stream).toList();
        List<String> stationCodes = stations.stream().map(Station::getCode).collect(Collectors.toList());
        Map<String, Map<String, Long>> stationAdjMap = createStationAdjMap(stationCodes);

        // 지역 간 최소 소요시간 맵 생성
        Map<String, Map<String, Long>> regionAdjMap = createRegionAdjMap(regionToStationMap, stationAdjMap);

        // TSP 알고리즘을 활용한 지역 방문 순서 계산
        List<String> reorderedRegionCodes = tspTaggedRegionCodes(regionAdjMap, taggedRegionCodes).stream().map(this::codeUntagging).toList();

        return reorderedRegionCodes;
    }

    private List<String> tspTaggedRegionCodes(Map<String, Map<String, Long>> regionAdjMap, List<String> taggedRegionCodes) {
        Map<Integer, String> toCode = new HashMap<>();
        int idx = 0;
        for (String regionCode : taggedRegionCodes) {
            toCode.put(idx++, regionCode);
        }

        int n = regionAdjMap.size();
        long[][] minSectionTime = new long[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                minSectionTime[i][j] = regionAdjMap.get(toCode.get(i)).get(toCode.get(j));
            }
        }

        int ALL_VISITED = (1 << n) - 1;
        long INF = StationAdjacency.INF;

        long[][] dp = new long[1 << n][n];
        for (long[] row : dp) Arrays.fill(row, INF);

        int[][] parent = new int[1 << n][n];
        for (int[] row : parent) Arrays.fill(row, -1);

        int startIdx = 0;
        int endIdx = n-1;
        dp[1 << startIdx][startIdx] = 0;

        for (int visited = 0; visited < (1 << n); visited++) {
            for (int last = 0; last < n; last++) {
                if ((visited & (1 << last)) == 0) continue;
                if (dp[visited][last] == INF) continue;

                for (int next = 0; next < n; next++) {
                    if ((visited & (1 << next)) != 0) continue;
                    if (minSectionTime[last][next] == INF) continue;

                    long newCost = dp[visited][last] + minSectionTime[last][next];
                    if (newCost < dp[visited | (1 << next)][next]) {
                        dp[visited | (1 << next)][next] = newCost;
                        parent[visited | (1 << next)][next] = last;
                    }
                }
            }
        }

        List<String> reordered = new ArrayList<>();
        long minCost = dp[ALL_VISITED][endIdx];
        if (minCost == INF) {
            return reordered;
        }

        int state = ALL_VISITED;
        int cur = endIdx;
        while (cur != -1) {
            reordered.add(toCode.get(cur));
            int temp = parent[state][cur];
            state &= ~(1 << cur);
            cur = temp;
        }

        Collections.reverse(reordered);
        return reordered;
    }

    private Map<String, Map<String, Long>> createRegionAdjMap(Map<String, List<Station>> regionToStationMap, Map<String, Map<String, Long>> stationAdjMap) {
        Map<String, Map<String, Long>> regionAdjMap = new HashMap<>();

        regionToStationMap.forEach((depRegionCode, depStations) -> {
            Map<String, Long> adjMap = new HashMap<>();

            regionToStationMap.forEach((arrRegionCode, arrStations) -> {
                long minSectionTime = StationAdjacency.INF;

                for (Station dep : depStations) {
                    for (Station arr : arrStations) {
                        String depCode = dep.getCode();
                        String arrCode = arr.getCode();
                        minSectionTime = Math.min(minSectionTime, stationAdjMap.get(depCode).get(arrCode));
                    }
                }

                adjMap.put(arrRegionCode, minSectionTime);
            });

            regionAdjMap.put(depRegionCode, adjMap);
        });

        return regionAdjMap;
    }

    private Map<String, List<Station>> createRegionToStations(List<String> taggedRegionCodes) {
        Map<String, List<Station>> regionToStationMap = new HashMap<>();
        for (String taggedRegionCode : taggedRegionCodes) {
            List<Station> stations = stationRepository.findAllByRegionCode(codeUntagging(taggedRegionCode));
            if (stations.isEmpty()) {
                Station station = stationRepository.findNearestByRegionCode(codeUntagging(taggedRegionCode));
                regionToStationMap.put(taggedRegionCode, List.of(station));
            } else {
                regionToStationMap.put(taggedRegionCode, stations);
            }
        }

        return regionToStationMap;
    }

    private Map<String, Map<String, Long>> createStationAdjMap(List<String> stationCodes) {
        // 기차역 간 인접 정보 로드
        Map<String, StationAdjacency> adjMap = new HashMap<>();
        stationCodes.forEach(code -> adjMap.put(code, findOrFetchStationAdjacencyInfo(code, stationCodes)));

        // 환승 정보 갱신 (최대 1회 환승만 허용)
        updateTransferInfo(adjMap);

        // 기차역 간 인접 맵 생성
        Map<String, Map<String, Long>> stationAdjMap = new HashMap<>();
        for (String depCode : stationCodes) {
            Map<String, Long> arrMap = new HashMap<>();
            adjMap.get(depCode).getInfos().forEach((arrCode, arrInfo) -> {
                arrMap.put(arrCode, arrInfo.minimumSectionTime());
            });
            stationAdjMap.put(depCode, arrMap);
        }

        return stationAdjMap;
    }

    private void updateTransferInfo(Map<String, StationAdjacency> adjMap) {
        for (String depCode : adjMap.keySet()) {
            for (String arrCode : adjMap.keySet()) {
                if (depCode.equals(arrCode)) {
                    continue;
                }

                StationAdjacency dep = adjMap.get(depCode);
                StationAdjacency arr = adjMap.get(arrCode);

                // 이미 갈 수 있는 경우를 제외
                if (dep.getInfos().get(arrCode).isMovable()) {
                    continue;
                }

                dep.getInfos().forEach((transitCode, depToTransit) -> {
                    // 출발역과 도착역에서 동시에 갈 수 없는 경유역을 제외
                    if (!arr.getInfos().containsKey(transitCode) ) {
                        return;
                    }
                    // 출발역에서 경유역까지 환승하여 가야 하거나, 갈 수 없는 경우를 제외
                    if (depToTransit.isTransfer() || !depToTransit.isMovable()) {
                        return;
                    }

                    StationAdjacency transit = findOrFetchStationAdjacencyInfo(transitCode, List.of(arrCode));
                    StationAdjacency.Info transitToArr = transit.getInfos().get(arrCode);

                    // 경유역에서 도착역까지 환승하여 가야 하거나, 갈 수 없는 경우를 제외
                    if (transitToArr.isTransfer() || !transitToArr.isMovable()) {
                        return;
                    }

                    // 경유 정보를 포함하여 데이터 갱신
                    Long totalTime = depToTransit.minimumSectionTime() + transitToArr.minimumSectionTime();
                    dep.upsertInfo(arrCode, totalTime, transitCode);
                });
            }
        }

        stationAdjacencyRepository.saveAll(adjMap.values());
    }

    private StationAdjacency findOrFetchStationAdjacencyInfo(String depCode, List<String> stationCodes) {
        StationAdjacency saInfo = stationAdjacencyRepository.findById(depCode).orElse(new StationAdjacency(depCode));

        for (String arrCode : stationCodes) {
            StationAdjacency.Info info = saInfo.getInfos().get(arrCode);

            if (info == null || info.updatedAt().isBefore(LocalDateTime.now().minusDays(7))) {
                GetTrainRoutesCommand command = new GetTrainRoutesCommand(
                        depCode,
                        arrCode,
                        LocalDate.now().plusDays(1),
                        999,
                        null,
                        null
                );
                TrainRouteResult result = trainApiService.getTrainRoutes(command);

                // 역간 최소 소요시간 업데이트
                Long minSectionTime = result.routes().stream()
                        .mapToLong(r -> Duration.between(r.depPlanTime(), r.arrPlanTime()).toMinutes())
                        .min()
                        .orElse(StationAdjacency.INF);
                saInfo.upsertInfo(arrCode, minSectionTime);
            }
        }

        stationAdjacencyRepository.save(saInfo);
        return saInfo;
    }

    private String codeUntagging(String regionCode) {
        return regionCode.substring(0, regionCode.length() - 1);
    }
}
