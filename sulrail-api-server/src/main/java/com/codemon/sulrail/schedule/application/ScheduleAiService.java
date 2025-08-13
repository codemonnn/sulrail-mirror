package com.codemon.sulrail.schedule.application;


import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.infra.ai.application.AiService;
import com.codemon.sulrail.infra.ai.application.command.RecommendPlacePlanCommand;
import com.codemon.sulrail.infra.ai.application.command.RecommendStationCommand;
import com.codemon.sulrail.infra.ai.application.result.RecommendPlacePlanResult;
import com.codemon.sulrail.infra.ai.application.result.RecommendStationResult;
import com.codemon.sulrail.infra.ai.application.result.RecommendStationResult.StationRecommendation;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.region.domain.Region;
import com.codemon.sulrail.schedule.application.command.ConfirmAiScheduleCommand;
import com.codemon.sulrail.schedule.application.command.CreateAiScheduleCommand;
import com.codemon.sulrail.schedule.application.command.RecreateAiScheduleCommand;
import com.codemon.sulrail.schedule.application.option.ScheduleStyle;
import com.codemon.sulrail.schedule.application.option.TrainType;
import com.codemon.sulrail.schedule.application.result.CreateAiScheduleResult;
import com.codemon.sulrail.schedule.domain.AiCreation;
import com.codemon.sulrail.schedule.domain.PlacePlan;
import com.codemon.sulrail.schedule.domain.Plan;
import com.codemon.sulrail.schedule.domain.Schedule;
import com.codemon.sulrail.schedule.domain.TrainPlan;
import com.codemon.sulrail.schedule.persistence.AiCreationRepository;
import com.codemon.sulrail.schedule.persistence.PlanRepository;
import com.codemon.sulrail.schedule.persistence.ScheduleRepository;
import com.codemon.sulrail.schedule.persistence.VPlaceRepository;
import com.codemon.sulrail.schedule.persistence.po.SearchVPlaceCommand;
import com.codemon.sulrail.schedule.persistence.po.VPlace;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import com.codemon.sulrail.train.application.TrainApiService;
import com.codemon.sulrail.train.application.command.GetTrainRoutesCommand;
import com.codemon.sulrail.train.application.result.TrainRouteResult;
import com.codemon.sulrail.train.domain.Station;
import com.codemon.sulrail.train.domain.TrainSectionTime;
import com.codemon.sulrail.train.persistence.StationRepository;
import com.codemon.sulrail.train.persistence.TrainTravelTimeRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ScheduleAiService {
    private final TrainTravelTimeRepository trainSectionTimeRepository;
    private final ScheduleRepository scheduleRepository;
    private final StationRepository stationRepository;
    private final MemberRepository memberRepository;
    private final VPlaceRepository vPlaceRepository;
    private final PlaceRepository placeRepository;
    private final PlanRepository planRepository;
    private final AiCreationRepository aiCreationRepository;

    private final TrainApiService trainApiService;
    private final AiService aiService;

    private final EmbeddingModel embeddingModel;

    public CreateAiScheduleResult recreateAiSchedule(RecreateAiScheduleCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);
        AiCreation aiCreation = aiCreationRepository.findById(command.scheduleId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_AI_CREATION_ID, String.valueOf(command.scheduleId())));

        if (!aiCreation.isOwnedBy(requester.getId())) {
            throw new SulrailException(ScheduleErrorCode.NOT_FOUND_AI_CREATION_ID, String.valueOf(command.scheduleId()));
        }

        CreateAiScheduleCommand createCommand = CreateAiScheduleCommand.from(aiCreation);

        return createAiSchedule(createCommand);
    }

    public void confirmAiSchedule(ConfirmAiScheduleCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        Schedule schedule = scheduleRepository.findById(command.scheduleId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, String.valueOf(command.scheduleId())));

        schedule.restore(requester);
    }

    public CreateAiScheduleResult createAiSchedule(CreateAiScheduleCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        String concept = String.format("%s와(과) 함께 하는 %s여행", command.companionType().getKeyword(), command.travelTheme().getKeyword());
        float[] embed = embeddingModel.embed(concept);
        List<Float> conceptVector = new ArrayList<>(embed.length);
        for (float v : embed) conceptVector.add(v);

        int regionCount = command.codes().size();

        // 지역코드, 인덱스 매핑
        Map<Integer, String> toRegionCode = new HashMap<>();
        Map<String, Integer> toIdx = new HashMap<>();
        Map<String, Long> toStationId = new HashMap<>();
        for (int i=0; i<regionCount; i++) {
            toRegionCode.put(i, command.codes().get(i));
            toIdx.put(command.codes().get(i), i);
        }

        // 지역별 기차역 가져오기 TODO: 함수로 빼기
        List<List<Station>> stationClusters = new ArrayList<>();
        for (int i=0; i<regionCount; i++) {
            String regionCode = command.codes().get(i);

            List<Station> stations = stationRepository.findAllByRegionCode(regionCode);
            if (stations.isEmpty()) {
                // TODO: 커스텀 에러 정의
                throw new RuntimeException(regionCode + " 에는 기차역이 없습니다.");
            }

            for (Station station : stations) {
                toStationId.put(station.getCode(), station.getId());
            }
            stationClusters.add(stations);
        }

        // 방문 지역 순서 계산
        List<Integer> orderOfRegions = calculateOrderOfRegions(stationClusters);

        // 지역 순서로 방문 기차역 추천
        List<StationRecommendation> stationRecommendations = getStationRecommendations(
                concept,
                orderOfRegions,
                stationClusters,
                toRegionCode
        );

        // 추천 시작, 먼저 스케줄 생성
        Schedule schedule = Schedule.builder()
                .owner(requester)
                .title(command.title())
                .startDate(command.start())
                .endDate(command.end())
                .aiCreated(false)
                .build();
        scheduleRepository.save(schedule);
        // TODO: 시연용으로 주석처리 되었습니다. 추후에 풀도록 하겠습니다.
        // schedule.delete(requester);

        TreeSet<Plan> plans = new TreeSet<>(Comparator.comparing(p -> p.getDate().atTime(p.getStartTime())));

        // 기차 플랜 선정
        List<TrainPlan> trainPlans = getTrainPlans(schedule, toStationId, stationRecommendations, command.start(), command.end());
        plans.addAll(trainPlans);

        // 플레이스 플랜 추천
        List<PlacePlan> placePlans = getPlacePlans(schedule, command, concept, conceptVector, plans);
        plans.addAll(placePlans);

        double seq = 10000.0;
        for (Plan plan : plans) {
            plan.updateSequence(requester, seq);
            seq += 10000;
        }
        planRepository.saveAll(plans);

        AiCreation aiCreation = AiCreation.builder()
                .scheduleId(schedule.getId())
                .requesterId(requester.getId())
                .title(command.title())
                .start(command.start())
                .end(command.end())
                .codes(command.codes())
                .travelTheme(command.travelTheme())
                .companionType(command.companionType())
                .scheduleStyle(command.scheduleStyle())
                .build();
        aiCreationRepository.save(aiCreation);

        return CreateAiScheduleResult.of(schedule, plans.stream().toList());
    }

    private List<PlacePlan> getPlacePlans(
            Schedule schedule,
            CreateAiScheduleCommand command,
            String concept,
            List<Float> conceptVector,
            TreeSet<Plan> plans
    ) {
        List<LocalTime> startTimes = new ArrayList<>();
        startTimes.add(LocalTime.of(13, 30));
        startTimes.add(LocalTime.of(19, 30));
        if (command.scheduleStyle().equals(ScheduleStyle.TIGHT)) {
            startTimes.add(LocalTime.of(10, 0));
            startTimes.add(LocalTime.of(15, 30));
        }
        Collections.sort(startTimes);

        RecommendPlacePlanCommand.RecommendPlacePlanCommandBuilder rppCommandBuilder = RecommendPlacePlanCommand.builder();
        rppCommandBuilder.concept(concept);

        TrainPlan last = (TrainPlan) plans.first();
        for (Plan plan : plans) {
            TrainPlan curr = (TrainPlan) plan;

            Station station = curr.getArrivalStation();

            double latitude = station.getLatitude();
            double longitude = station.getLongitude();

            List<LocalDateTime> times = new ArrayList<>();

            LocalDate date = last.getArrivalTime().toLocalDate();
            LocalDate endDate = curr.getDepartureTime().toLocalDate().plusDays(1);
            while (date.isBefore(endDate)) {
                for (LocalTime startTime : startTimes) {
                    LocalDateTime start = LocalDateTime.of(date, startTime);
                    LocalDateTime end = LocalDateTime.of(date, startTime.plusHours(2));
                    if (start.isBefore(last.getArrivalTime())) {
                        continue;
                    }
                    if (end.isAfter(curr.getDepartureTime())) {
                        break;
                    }
                    times.add(start);
                }
                date = date.plusDays(1);
            }
            if (times.isEmpty()) {
                continue;
            }

            List<VPlace> candidates = new ArrayList<>();
            command.travelTheme().getCategories().forEach(category -> {
                SearchVPlaceCommand searchCommand = SearchVPlaceCommand.builder()
                        .textVector(conceptVector)
                        .geoInfo(latitude, longitude, 15000.0f)
                        .firstCategory(category.first())
                        .secondCategories(category.seconds())
                        .isRandom(true)
                        .threshold(0.6f)
                        .limit(10)
                        .build();
                candidates.addAll(vPlaceRepository.search(searchCommand));
            });

            rppCommandBuilder.addRecommend(station, times, candidates);
            last = curr;
        }

        List<PlacePlan> placePlans = new ArrayList<>();
        RecommendPlacePlanResult rppResult = aiService.recommendPlacePlan(rppCommandBuilder.build());
        rppResult.getRecommendations().forEach(r -> {
            Place place = placeRepository.getReferenceById(r.getPlaceId());
            PlacePlan plan = PlacePlan.builder()
                    .schedule(schedule)
                    .place(place)
                    .date(r.getTime().toLocalDate())
                    .startTime(r.getTime().toLocalTime())
                    .build();
            placePlans.add(plan);
        });
        return placePlans;
    }

    private List<StationRecommendation> getStationRecommendations(
            String concept,
            List<Integer> orderOfRegions,
            List<List<Station>> regionStations,
            Map<Integer, String> toRegionCode
    ) {
        RecommendStationCommand.RecommendStationCommandBuilder srCommandBuilder = RecommendStationCommand.builder()
                .concept(concept);

        for (Integer regionIdx : orderOfRegions) {
            List<Station> stations = regionStations.get(regionIdx);

            Region region = stations.getFirst().getRegion();
            String regionCode = toRegionCode.get(regionIdx);
            String regionName = toRegionCode.get(regionIdx).length() < 3
                    ? region.getSdName()
                    : region.getSggName();
            srCommandBuilder.addRegion(regionCode, regionName, stations);
        }

        RecommendStationCommand srCommand = srCommandBuilder.build();
        RecommendStationResult srResult = aiService.recommendStation(srCommand);
        return srResult.getRecommendations();
    }


    private List<TrainPlan> getTrainPlans(Schedule schedule, Map<String, Long> toStationId, List<StationRecommendation> stationRecommendations, LocalDate start, LocalDate end) {
        List<RoutePair> candidateRoutes = buildCandidateRoutes(stationRecommendations, start, end);
        List<Route> selectedRoutes = selectOptimalRoutes(candidateRoutes);

        List<TrainPlan> trainPlans = new ArrayList<>();
        for (Route route : selectedRoutes) {
            Station depStation = stationRepository.getReferenceById(toStationId.get(route.depStationCode));
            Station arrStation = stationRepository.getReferenceById(toStationId.get(route.arrStationCode));

            TrainPlan trainPlan = TrainPlan.builder()
                    .schedule(schedule)
                    .trainType(TrainType.getByGrade(route.trainGradeName).orElse(TrainType.UNKNOWN))
                    .departureStation(depStation)
                    .arrivalStation(arrStation)
                    .departureTime(route.depPlanTime)
                    .arrivalTime(route.arrPlanTime)
                    .build();
            trainPlans.add(trainPlan);
        }
        return trainPlans;
    }

    private List<RoutePair> buildCandidateRoutes(List<StationRecommendation> stationRecommendations, LocalDate start, LocalDate end) {
        LocalDateTime startTime = start.atTime(9, 0);
        LocalDateTime endTime = end.atTime(20, 0);
        long totalMinute = Duration.between(startTime, endTime).toMinutes();

        LocalDateTime currTime = startTime;
        List<RoutePair> candidateRoutes = new ArrayList<>();
        for (int nextIdx = 1; nextIdx < stationRecommendations.size(); nextIdx++) {
            StationRecommendation currStation = stationRecommendations.get(nextIdx - 1);
            StationRecommendation nextStation = stationRecommendations.get(nextIdx);

            List<Route> routes = getFilteredRoutes(
                    currStation.getStationCode(),
                    nextStation.getStationCode(),
                    currTime.toLocalDate()
            );
            routes = new ArrayList<>(routes);

            final LocalDateTime referenceTime = currTime;
            routes.sort(Comparator.comparing(r ->
                    Math.abs(Duration.between(r.depPlanTime, referenceTime).toMinutes()))
            );
            Route ktx = null;
            Route general = null;
            for (Route route : routes) {
                if (!candidateRoutes.isEmpty()) {
                    RoutePair lastPair = candidateRoutes.getLast();
                    if ((lastPair.ktx != null && lastPair.ktx.arrPlanTime.isAfter(route.depPlanTime))
                            || (lastPair.general != null && lastPair.general.arrPlanTime.isAfter(route.depPlanTime))) {
                        continue;
                    }
                }
                if (isKtx(route.trainGradeName) && ktx == null) {
                    ktx = route;
                } else if (general == null) {
                    general = route;
                }

                if (ktx != null && general != null) {
                    break;
                }
            }
            candidateRoutes.add(new RoutePair(ktx, general));
            currTime = currTime.plusMinutes(totalMinute * nextStation.getStayRatio() / 100);
        }
        return candidateRoutes;
    }

    private boolean isKtx(String trainGradeName) {
        return trainGradeName.toLowerCase().contains("ktx");
    }

    private List<Route> selectOptimalRoutes(List<RoutePair> candidateRoutes) {
        int n = candidateRoutes.size();
        long INF = Long.MAX_VALUE >> 1;
        long[][] dp = new long[n][3];
        boolean[][] ktx = new boolean[n][3];

        for (int i = 0; i < n; i++) {
            Arrays.fill(dp[i], INF);
        }

        if (candidateRoutes.getFirst().general != null) {
            dp[0][0] = candidateRoutes.getFirst().general.sectionTime;
            ktx[0][0] = false;
        }
        if (candidateRoutes.getFirst().ktx != null) {
            dp[0][1] = candidateRoutes.getFirst().ktx.sectionTime;
            ktx[0][1] = true;
        }

        for (int i = 1; i < n; i++) {
            for (int k = 0; k < 3; k++) {
                if (candidateRoutes.get(i).general != null && dp[i-1][k] != INF) {
                    long cost = dp[i-1][k] + candidateRoutes.get(i).general.sectionTime;
                    if (cost < dp[i][k]) {
                        dp[i][k] = cost;
                        ktx[i][k] = false;
                    }
                }

                if (k > 0 && candidateRoutes.get(i).ktx != null && dp[i-1][k-1] != INF) {
                    long cost = dp[i-1][k-1] + candidateRoutes.get(i).ktx.sectionTime;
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

        List<Route> result = new ArrayList<>();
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

    private List<Route> getFilteredRoutes(String depStationCode, String arrStationCode, LocalDate date) {
        GetTrainRoutesCommand command = new GetTrainRoutesCommand(
                depStationCode,
                arrStationCode,
                date,
                999,
                null,
                null
        );
        TrainRouteResult trainRouteResult = trainApiService.getTrainRoutes(command);

        return trainRouteResult.routes().stream()
                .map(r -> Route.of(r, depStationCode, arrStationCode))
                .filter(this::routeFilter)
                .toList();
    }

    private long[][] getSectionTime(List<List<Station>> regionStations) {
        int regionCount = regionStations.size();
        long[][] minSectionTime = new long[regionCount][regionCount];

        for (int i=0; i<regionCount; i++) {
            Arrays.fill(minSectionTime[i], Long.MAX_VALUE >> 1);
        }

        for (int depIdx=0; depIdx<regionCount; depIdx++) {
            for (int arrIdx=0; arrIdx<regionCount; arrIdx++) {

                for (Station depStation : regionStations.get(depIdx)) {
                    for (Station arrStation : regionStations.get(arrIdx)) {
                        if (depStation.getCode().equals(arrStation.getCode())) {
                            continue;
                        }
                        String id = TrainSectionTime.toId(depStation.getCode(), arrStation.getCode());
                        TrainSectionTime trainSectionTime = trainSectionTimeRepository.findById(id).orElseGet(() -> {
                            GetTrainRoutesCommand command = new GetTrainRoutesCommand(
                                    depStation.getCode(),
                                    arrStation.getCode(),
                                    LocalDate.now().plusDays(1),
                                    999,
                                    null,
                                    null
                            );
                            TrainRouteResult trainRouteResult = trainApiService.getTrainRoutes(command);
                            Long minRouteTime = trainRouteResult.routes().stream()
                                    .map(r -> Route.of(r, depStation.getCode(), arrStation.getCode()))
                                    .mapToLong(r -> Duration.between(r.depPlanTime, r.arrPlanTime).toMinutes())
                                    .min()
                                    .orElse(Long.MAX_VALUE >> 1);

                            TrainSectionTime newTrainSectionTime = new TrainSectionTime(
                                    depStation.getCode(),
                                    arrStation.getCode(),
                                    minRouteTime
                            );
                            trainSectionTimeRepository.save(newTrainSectionTime);
                            return newTrainSectionTime;
                        });
                        minSectionTime[depIdx][arrIdx] = Math.min(minSectionTime[depIdx][arrIdx], trainSectionTime.getSectionTime());
                    }
                }
            }
        }
        return minSectionTime;
    }

    private List<Integer> calculateOrderOfRegions(List<List<Station>> regionStations) {
        // 지역간 최소 이동시간
        long[][] minSectionTime = getSectionTime(regionStations);

        int n = minSectionTime.length;
        int ALL_VISITED = (1 << n) - 1;
        long INF = Long.MAX_VALUE >> 1;

        long[][] dp = new long[1 << n][ALL_VISITED];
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

        List<Integer> order = new ArrayList<>();
        long minCost = dp[ALL_VISITED][endIdx];
        if (minCost == INF) {
            return order;
        }

        int state = ALL_VISITED;
        int cur = endIdx;
        while (cur != -1) {
            order.add(cur);
            int temp = parent[state][cur];
            state &= ~(1 << cur);
            cur = temp;
        }

        Collections.reverse(order);
        return order;
    }

    private record Route(
            int trainNo,
            String depPlaceName,
            String arrPlaceName,
            LocalDateTime depPlanTime,
            LocalDateTime arrPlanTime,
            String trainGradeName,
            int adultCharge,
            String depStationCode,
            String arrStationCode,
            Long sectionTime
    ) {
        static Route of(
                TrainRouteResult.Route route,
                String depStationCode,
                String arrStationCode
        ) {
            return new Route(
                    route.trainNo(),
                    route.depPlaceName(),
                    route.arrPlaceName(),
                    route.depPlanTime(),
                    route.arrPlanTime(),
                    route.trainGradeName(),
                    route.adultCharge(),
                    depStationCode,
                    arrStationCode,
                    Duration.between(route.depPlanTime(), route.arrPlanTime()).toMinutes()
            );
        }
    }

    private record RoutePair(
            Route ktx,
            Route general
    ) {}

    private record TimePair(
            LocalTime start,
            LocalTime end
    ) {
        boolean inRange(LocalTime target) {
            return !target.isBefore(start) && !target.isAfter(end);
        }
    }

    private boolean routeFilter(Route route) {
        List<TimePair> allowDepTimes = List.of(
                new TimePair(LocalTime.of(13, 30), LocalTime.of(14,0)),
                new TimePair(LocalTime.of(19, 30), LocalTime.of(20, 30))
        );
        List<TimePair> allowArrTimes = List.of(
                new TimePair(LocalTime.of(10, 30), LocalTime.of(11, 30)),
                new TimePair(LocalTime.of(16, 30), LocalTime.of(17, 30))
        );

        LocalTime depTime = route.depPlanTime().toLocalTime();
        LocalTime arrTime = route.arrPlanTime().toLocalTime();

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
}
