package com.codemon.sulrail.schedule.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.schedule.application.command.CreateCustomPlanCommand;
import com.codemon.sulrail.schedule.application.command.CreatePlacePlanCommand;
import com.codemon.sulrail.schedule.application.command.CreateScheduleCommand;
import com.codemon.sulrail.schedule.application.command.CreateTrainPlanCommand;
import com.codemon.sulrail.schedule.application.command.SearchScheduleCommand;
import com.codemon.sulrail.schedule.application.command.UpdatePlacePlanCommand;
import com.codemon.sulrail.schedule.application.result.CreateCustomPlanResult;
import com.codemon.sulrail.schedule.application.result.CreatePlacePlanResult;
import com.codemon.sulrail.schedule.application.result.CreateScheduleResult;
import com.codemon.sulrail.schedule.application.result.CreateTrainPlanResult;
import com.codemon.sulrail.schedule.application.result.SearchScheduleResult;
import com.codemon.sulrail.schedule.domain.CustomPlan;
import com.codemon.sulrail.schedule.domain.PlacePlan;
import com.codemon.sulrail.schedule.domain.Plan;
import com.codemon.sulrail.schedule.domain.Schedule;
import com.codemon.sulrail.schedule.domain.TrainPlan;
import com.codemon.sulrail.schedule.persistence.CustomPlanRepository;
import com.codemon.sulrail.schedule.persistence.PlanRepository;
import com.codemon.sulrail.schedule.persistence.ScheduleQueryRepository;
import com.codemon.sulrail.schedule.persistence.ScheduleRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import com.codemon.sulrail.train.domain.Station;
import com.codemon.sulrail.train.persistence.StationRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;


@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final MemberRepository memberRepository;
    private final PlanRepository planRepository;
    private final CustomPlanRepository customPlanRepository;
    private final PlaceRepository placeRepository;
    private final ScheduleQueryRepository scheduleQueryRepository;
    private final StationRepository stationRepository;

    public CreateScheduleResult createSchedule(CreateScheduleCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member member = memberRepository.getReferenceById(userId);

        Schedule schedule = Schedule.builder()
                .owner(member)
                .title(command.title())
                .startDate(command.startDate())
                .endDate(command.endDate())
                .aiCreated(false)
                .build();
        scheduleRepository.save(schedule);
        return new CreateScheduleResult(schedule.getId());
    }

    public void deleteSchedule(Long scheduleId) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member member = memberRepository.getReferenceById(userId);
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, scheduleId.toString()));

        schedule.delete(member);
    }

    public CreatePlacePlanResult createPlacePlan(CreatePlacePlanCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);
        Schedule schedule = scheduleRepository.findByIdAndIsDeletedFalse(command.scheduleId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, command.scheduleId().toString()));

        if (!schedule.isOwnedBy(requester)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN);
        }
        if (command.date().isBefore(schedule.getStartDate()) || command.date().isAfter(schedule.getEndDate())) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_DATE_OUT_OF_RANGE, schedule.getStartDate().toString(), schedule.getEndDate().toString());
        }
        // NOTE: place 에는 현재 논리 삭제가 존재하지 않아, place 존재 여부만 검사합니다.
        if (!placeRepository.existsById(command.placeId())) {
            throw new SulrailException(ScheduleErrorCode.NOT_FOUND_PLACE_ID, command.placeId().toString());
        }

        Place place = placeRepository.getReferenceById(command.placeId());
        Double lastSequence = planRepository.findMaxSequenceByScheduleIdAndDate(command.scheduleId(), command.date())
                .orElse(0d);

        PlacePlan plan = PlacePlan.builder()
                .schedule(schedule)
                .date(command.date())
                .sequence(lastSequence + 1d)
                .place(place)
                .build();
        planRepository.save(plan);

        return new CreatePlacePlanResult(plan.getId());
    }

    public void updatePlacePlan(UpdatePlacePlanCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);
        // TODO: 불가능한 시간대의 경우 예외처리 해야합니다

        Plan plan = planRepository.findById(command.planId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, command.planId().toString()));

        if (!(plan instanceof PlacePlan)) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_INVALID_PLAN_TYPE);
        }

        plan.updateTime(requester, command.startTime());
    }

    public CreateCustomPlanResult createCustomPlan(CreateCustomPlanCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        Schedule schedule = scheduleRepository.findByIdAndIsDeletedFalse(command.scheduleId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, command.scheduleId().toString()));

        if (!schedule.isOwnedBy(requester)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN);
        }

        if (command.date().isBefore(schedule.getStartDate()) || command.date().isAfter(schedule.getEndDate())) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_DATE_OUT_OF_RANGE,
                    schedule.getStartDate().toString(), schedule.getEndDate().toString());
        }

        Double lastSequence = planRepository.findMaxSequenceByScheduleIdAndDate(command.scheduleId(), command.date())
                .orElse(0d);

        CustomPlan customPlan = CustomPlan.builder()
                .schedule(schedule)
                .date(command.date())
                .startTime(command.startTime())
                .sequence(lastSequence + 1d)
                .title(command.title())
                .content(command.content())
                .address(command.address())
                .latitude(command.latitude())
                .longitude(command.longitude())
                .build();

        planRepository.save(customPlan);
        customPlanRepository.save(customPlan);

        return new CreateCustomPlanResult(customPlan.getId());
    }

    public CreateTrainPlanResult createTrainPlan(CreateTrainPlanCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        Schedule schedule = scheduleRepository.findByIdAndIsDeletedFalse(command.scheduleId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, command.scheduleId().toString()));
        LocalDate planDate = command.departTime().toLocalDate();

        if (!schedule.isOwnedBy(requester)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN);
        }
        if (planDate.isBefore(schedule.getStartDate()) || planDate.isAfter(schedule.getEndDate())) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_DATE_OUT_OF_RANGE,
                    schedule.getStartDate().toString(), schedule.getEndDate().toString());
        }
        if (!stationRepository.existsById(command.startStationId())) {
            throw new SulrailException(ScheduleErrorCode.NOT_FOUND_STATION_ID, command.startStationId().toString());
        }
        if (!stationRepository.existsById(command.endStationId())) {
            throw new SulrailException(ScheduleErrorCode.NOT_FOUND_STATION_ID, command.endStationId().toString());
        }

        Station startStation = stationRepository.getReferenceById(command.startStationId());
        Station endStation = stationRepository.getReferenceById(command.endStationId());
        Double lastSequence = planRepository.findMaxSequenceByScheduleIdAndDate(command.scheduleId(), planDate)
                .orElse(0d);

        TrainPlan trainPlan = TrainPlan.builder()
                .schedule(schedule)
                .startTime(command.departTime().toLocalTime())
                .sequence(lastSequence + 1d)
                .startStation(startStation)
                .endStation(endStation)
                .departTime(command.departTime())
                .arriveTime(command.arriveTime())
                .build();
        planRepository.save(trainPlan);

        return new CreateTrainPlanResult(trainPlan.getId());
    }

    public void deletePlan(Long planId) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, planId.toString()));

        plan.delete(requester);
    }

    @Transactional(readOnly = true)
    public SearchScheduleResult searchSchedule(SearchScheduleCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        Slice<Schedule> schedules = scheduleQueryRepository.searchSchedule(command, requester);

        List<Long> scheduleIds = schedules.getContent().stream().map(Schedule::getId).toList();
        Map<Long, List<String>> scheduleIdToRegionNamesMap = scheduleQueryRepository.findRegionNamesByScheduleIds(scheduleIds);

        return SearchScheduleResult.of(schedules.getContent(), schedules.hasNext(), scheduleIdToRegionNamesMap);
    }
}
