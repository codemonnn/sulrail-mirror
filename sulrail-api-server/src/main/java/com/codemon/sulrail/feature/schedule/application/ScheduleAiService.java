package com.codemon.sulrail.feature.schedule.application;


import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.TrainErrorCode;
import com.codemon.sulrail.feature.schedule.application.util.MealPlanRecommender;
import com.codemon.sulrail.feature.schedule.application.util.PlacePlanRecommender;
import com.codemon.sulrail.feature.schedule.application.util.RecommendedPlacePlan;
import com.codemon.sulrail.feature.schedule.application.util.ReorderRegionAggregator;
import com.codemon.sulrail.feature.schedule.application.util.TrainPlanAggregator;
import com.codemon.sulrail.feature.schedule.application.util.TrainRoute;
import com.codemon.sulrail.feature.schedule.persistence.AiCreationRepository;
import com.codemon.sulrail.feature.schedule.persistence.PlanRepository;
import com.codemon.sulrail.feature.schedule.persistence.ScheduleRepository;
import com.codemon.sulrail.feature.schedule.persistence.TemporaryScheduleDtoRepository;
import com.codemon.sulrail.infra.qdrant.util.VectorUtil;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.feature.member.persistence.po.VMember;
import com.codemon.sulrail.feature.member.util.VMemberManager;
import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.place.persistence.PlaceRepository;
import com.codemon.sulrail.feature.schedule.application.command.ConfirmAiScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.command.CreateAiScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.command.FindAiScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.command.RecreateAiScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.option.CompanionType;
import com.codemon.sulrail.feature.schedule.application.option.ScheduleStyle;
import com.codemon.sulrail.feature.schedule.application.option.TrainType;
import com.codemon.sulrail.feature.schedule.application.option.TravelTheme;
import com.codemon.sulrail.feature.schedule.application.result.ConfirmAiScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.CreateAiScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.FindAiScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.RecreateAiScheduleResult;
import com.codemon.sulrail.feature.schedule.domain.AiCreation;
import com.codemon.sulrail.feature.schedule.domain.PlacePlan;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import com.codemon.sulrail.feature.schedule.domain.Schedule;
import com.codemon.sulrail.feature.schedule.domain.TrainPlan;
import com.codemon.sulrail.feature.schedule.persistence.dto.PlacePlanDto;
import com.codemon.sulrail.feature.schedule.persistence.dto.PlanDto;
import com.codemon.sulrail.feature.schedule.persistence.dto.TemporaryScheduleDto;
import com.codemon.sulrail.feature.schedule.persistence.dto.TrainPlanDto;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import com.codemon.sulrail.feature.train.domain.Station;
import com.codemon.sulrail.feature.train.persistence.StationRepository;
import com.google.common.primitives.Floats;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ScheduleAiService {
    private final MemberRepository memberRepository;
    private final ScheduleRepository scheduleRepository;
    private final StationRepository stationRepository;
    private final PlanRepository planRepository;
    private final PlaceRepository placeRepository;

    private final AiCreationRepository aiCreationRepository;
    private final TemporaryScheduleDtoRepository temporaryScheduleDtoRepository;

    private final ReorderRegionAggregator reorderRegionAggregator;
    private final TrainPlanAggregator trainPlanAggregator;
    private final PlacePlanRecommender placePlanRecommender;
    private final EmbeddingModel embeddingModel;
    private final VMemberManager vMemberManager;
    private final MealPlanRecommender mealPlanRecommender;

    @Transactional(readOnly = true)
    public RecreateAiScheduleResult recreateAiSchedule(RecreateAiScheduleCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        // TODO: 커스텀 예외처리
        AiCreation aiCreation = aiCreationRepository.findById(command.aiCreationId())
                .orElseThrow(() -> new RuntimeException("캐싱된 요청을 찾을 수 없습니다"));
        if (!aiCreation.isOwnedBy(requester)) {
            throw new RuntimeException("캐싱된 요청을 찾을 수 없습니다");
        }

        CreateAiScheduleCommand createCommand = aiCreation.toCreateAiScheduleCommand();
        CreateAiScheduleResult createResult = createAiSchedule(createCommand);

        return new RecreateAiScheduleResult(createResult.aiCreationId());
    }

    @Transactional
    public FindAiScheduleResult findAiSchedule(FindAiScheduleCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        ScheduleDetail detail = getScheduleDetail(requester, command.aiCreationId());

        return FindAiScheduleResult.of(detail.schedule, detail.plans);
    }

    @Transactional
    public ConfirmAiScheduleResult confirmAiSchedule(ConfirmAiScheduleCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        ScheduleDetail detail = getScheduleDetail(requester, command.aiCreationId());

        scheduleRepository.save(detail.schedule);
        planRepository.saveAll(detail.plans);
        temporaryScheduleDtoRepository.deleteById(command.aiCreationId());

        return new ConfirmAiScheduleResult(detail.schedule.getId());
    }

    @Transactional(readOnly = true)
    public CreateAiScheduleResult createAiSchedule(CreateAiScheduleCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);
        VMember vRequester = vMemberManager.findOrCreateById(userId);

        Schedule schedule = Schedule.builder()
                .owner(requester)
                .title(command.title())
                .startDate(command.start())
                .endDate(command.end())
                .aiCreated(false)
                .build();
        schedule.delete(requester);
        TreeSet<Plan> plans = new TreeSet<>(Comparator.comparing(p -> p.getDate().atTime(p.getStartTime())));

        // 임베딩용 텍스트, 벡터 생성
        String concept = createConcept(command.title(), command.companionType(), command.travelTheme());
        List<Float> conceptVector = Floats.asList(embeddingModel.embed(concept));
        conceptVector = VectorUtil.mergeVectorsByRatio(conceptVector, vRequester.getTextVector(), 3, 1);

        // 지역 순서 재분배
        List<String> reorderedRegionCodes = reorderRegionAggregator.reorderRegionCodes(command.codes());

        List<TrainPlan> trainPlans = createTrainPlans(concept, command, reorderedRegionCodes);
        plans.addAll(trainPlans);

        List<PlacePlan> placePlans = createPlacePlans(concept, conceptVector, command, trainPlans);
        plans.addAll(placePlans);

        List<PlacePlan> mealPlans = createMealPlans(concept, conceptVector, new ArrayList<>(plans));
        plans.addAll(mealPlans);

        // 생성된 스케줄 캐싱
        TemporaryScheduleDto tempScheduleDto = TemporaryScheduleDto.from(schedule, plans.stream().toList());
        temporaryScheduleDtoRepository.save(tempScheduleDto);

        // 요청 정보 캐싱
        AiCreation aiCreation = AiCreation.from(tempScheduleDto.getAiCreationId(), requester, command);
        aiCreationRepository.save(aiCreation);

        return new CreateAiScheduleResult(tempScheduleDto.getAiCreationId());
    }

    private String createConcept(String title, CompanionType companionType, TravelTheme travelTheme) {
        final String CONCEPT_TEMPLATE = "%s, %s와 함께하는 %s 여행";
        return CONCEPT_TEMPLATE.formatted(title, companionType.getKeyword(), travelTheme.getKeyword());
    }

    private List<TrainPlan> createTrainPlans(
            String concept,
            CreateAiScheduleCommand command,
            List<String> reorderedRegionCodes
    ) {
        // 기차 경로 계산
        List<TrainRoute> trainRoutes = trainPlanAggregator.calcTrainRoutes(concept, command.start(), command.end(), reorderedRegionCodes);

        List<TrainPlan> trainPlans = new ArrayList<>();
        for (TrainRoute route : trainRoutes) {
            Station depStation = stationRepository.findByCode(route.depStationCode())
                    .orElseThrow(() -> new SulrailException(TrainErrorCode.NOT_FOUND_STATION_CODE, route.depStationCode()));
            Station arrStation = stationRepository.findByCode(route.arrStationCode())
                    .orElseThrow(() -> new SulrailException(TrainErrorCode.NOT_FOUND_STATION_CODE, route.arrStationCode()));

            TrainPlan plan = TrainPlan.builder()
                    .trainType(TrainType.getByGrade(route.trainGradeName()).orElse(TrainType.UNKNOWN))
                    .departureStation(depStation)
                    .arrivalStation(arrStation)
                    .departureTime(route.depPlanTime())
                    .arrivalTime(route.arrPlanTime())
                    .build();
            trainPlans.add(plan);
        }
        return trainPlans;
    }

    private List<PlacePlan> createPlacePlans(
            String concept,
            List<Float> conceptVector,
            CreateAiScheduleCommand command,
            List<TrainPlan> plans
    ) {
        List<RecommendedPlacePlan> recommendedPlacePlan = placePlanRecommender.recommendPlacePlans(
                concept,
                conceptVector,
                command.travelTheme(),
                plans,
                command.scheduleStyle().equals(ScheduleStyle.TIGHT)
        );

        List<PlacePlan> placePlans = new ArrayList<>();
        for (RecommendedPlacePlan recommended : recommendedPlacePlan) {
            Place place = placeRepository.getReferenceById(recommended.placeId());

            PlacePlan plan = PlacePlan.builder()
                    .place(place)
                    .date(recommended.date())
                    .startTime(recommended.startTime())
                    .build();
            placePlans.add(plan);
        }
        return placePlans;
    }

    private List<PlacePlan> createMealPlans(
            String concept,
            List<Float> conceptVector,
            List<Plan> plans
    ) {
        List<RecommendedPlacePlan> recommendedMealPlans = mealPlanRecommender.recommendMealPlan(
                concept,
                conceptVector,
                plans
        );

        List<PlacePlan> mealPlans = new ArrayList<>();
        for (RecommendedPlacePlan recommended : recommendedMealPlans) {
            Place place = placeRepository.getReferenceById(recommended.placeId());

            PlacePlan plan = PlacePlan.builder()
                    .place(place)
                    .date(recommended.date())
                    .startTime(recommended.startTime())
                    .build();
            mealPlans.add(plan);
        }
        return mealPlans;
    }

    private ScheduleDetail getScheduleDetail(Member requester, String aiCreationId) {
        // TODO: 커스텀 예외처리
        TemporaryScheduleDto tempScheduleDto = temporaryScheduleDtoRepository.findById(aiCreationId)
                .orElseThrow(() -> new RuntimeException("임시 스케줄을 찾을 수 없음"));

        if (!requester.getId().equals(tempScheduleDto.getOwnerId())) {
            throw new RuntimeException("임시 스케줄을 찾을 수 없음");
        }

        Schedule schedule = Schedule.builder()
                .owner(requester)
                .title(tempScheduleDto.getTitle())
                .startDate(tempScheduleDto.getStartDate())
                .endDate(tempScheduleDto.getEndDate())
                .aiCreated(false)
                .build();

        List<Plan> plans = new ArrayList<>();
        for (PlanDto planDto : tempScheduleDto.getPlans()) {
            Plan plan;
            if (planDto instanceof PlacePlanDto dto) {
                Place place = placeRepository.getReferenceById(dto.getPlaceId());
                plan = PlacePlan.builder()
                        .schedule(schedule)
                        .date(dto.getDate())
                        .startTime(dto.getStartTime())
                        .sequence(dto.getSequence())
                        .place(place)
                        .build();
            } else if (planDto instanceof TrainPlanDto dto) {
                Station departureStation = stationRepository.getReferenceById(dto.getDepartureStationId());
                Station arrivalStation = stationRepository.getReferenceById(dto.getArrivalStationId());
                plan = TrainPlan.builder()
                        .schedule(schedule)
                        .sequence(dto.getSequence())
                        .trainType(dto.getTrainType())
                        .departureStation(departureStation)
                        .arrivalStation(arrivalStation)
                        .departureTime(dto.getDepartureTime())
                        .arrivalTime(dto.getArrivalTime())
                        .build();
            } else {
                // TODO: 커스텀 예외 정의하기
                throw new RuntimeException("플랜 DTO를 변환할 수 없습니다");
            }
            plans.add(plan);
        }

        return new ScheduleDetail(schedule, plans);
    }

    private record ScheduleDetail(
            Schedule schedule,
            List<Plan> plans
    ) {}
}
