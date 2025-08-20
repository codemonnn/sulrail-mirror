package com.codemon.sulrail.feature.schedule.application;


import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.external.kakao.AddressService;
import com.codemon.sulrail.external.kakao.dto.TransformCoordinateResult;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.place.persistence.PlaceRepository;
import com.codemon.sulrail.feature.schedule.persistence.CustomPlanRepository;
import com.codemon.sulrail.feature.schedule.persistence.PlanRepository;
import com.codemon.sulrail.feature.schedule.persistence.ScheduleRepository;
import com.codemon.sulrail.feature.schedule.application.command.CreateCustomPlanCommand;
import com.codemon.sulrail.feature.schedule.application.command.CreatePlacePlanCommand;
import com.codemon.sulrail.feature.schedule.application.command.CreateTrainPlanCommand;
import com.codemon.sulrail.feature.schedule.application.command.UpdateCustomPlanCommand;
import com.codemon.sulrail.feature.schedule.application.command.UpdatePlacePlanCommand;
import com.codemon.sulrail.feature.schedule.application.command.UpdatePlanSequenceCommand;
import com.codemon.sulrail.feature.schedule.application.option.SequencePair;
import com.codemon.sulrail.feature.schedule.application.result.CreateCustomPlanResult;
import com.codemon.sulrail.feature.schedule.application.result.CreatePlacePlanResult;
import com.codemon.sulrail.feature.schedule.application.result.CreateTrainPlanResult;
import com.codemon.sulrail.feature.schedule.application.result.SearchClosestPlanResult;
import com.codemon.sulrail.feature.schedule.domain.CustomPlan;
import com.codemon.sulrail.feature.schedule.domain.PlacePlan;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import com.codemon.sulrail.feature.schedule.domain.Schedule;
import com.codemon.sulrail.feature.schedule.domain.TrainPlan;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import com.codemon.sulrail.feature.train.domain.Station;
import com.codemon.sulrail.feature.train.persistence.StationRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class PlanService {
    private final AddressService addressService;
    private final ScheduleRepository scheduleRepository;
    private final MemberRepository memberRepository;
    private final PlanRepository planRepository;
    private final CustomPlanRepository customPlanRepository;
    private final PlaceRepository placeRepository;
    private final StationRepository stationRepository;

    @Transactional
    public void updatePlanSequence(UpdatePlanSequenceCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        // TODO: 너무 많은 중간값 사용시 충돌이 발생할 수 있으므로, 특정 조건(예: nextSequence - prevSequence < 1e-8)이 되는경우 재정렬이 필요합니다.

        if (command.planId().equals(command.anchorPlanId())) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_SAME_PLAN_AND_ANCHOR);
        }

        Plan destPlan = planRepository.findByIdAndIsDeletedFalse(command.planId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, command.planId().toString()));
        Plan anchorPlan = planRepository.findByIdAndIsDeletedFalse(command.anchorPlanId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, command.anchorPlanId().toString()));

        if (!destPlan.getSchedule().equals(anchorPlan.getSchedule())) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_PLAN_SCHEDULE_MISMATCH);
        }
        if (!destPlan.getDate().equals(anchorPlan.getDate())) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_DIFFERENT_DATE_FROM_ANCHOR);
        }

        SequencePair sequencePair = command.direction()
                .getRange(planRepository, destPlan.getSchedule().getId(), anchorPlan.getDate(), anchorPlan.getSequence());

        Double newSequence = (sequencePair.prev() + sequencePair.next()) / 2d;
        destPlan.updateSequence(requester, newSequence);
    }

    @Transactional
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
                .startTime(command.startTime())
                .sequence(lastSequence + 10000d)
                .place(place)
                .build();
        planRepository.save(plan);

        return new CreatePlacePlanResult(plan.getId());
    }

    @Transactional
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
                .sequence(lastSequence + 10000d)
                .title(command.title())
                .content(command.content())
                .address(command.address())
                .build();

        if (command.address() != null) {
            setLatLng(customPlan, requester);
        }

        planRepository.save(customPlan);
        customPlanRepository.save(customPlan);

        return new CreateCustomPlanResult(customPlan.getId());
    }

    @Transactional
    public CreateTrainPlanResult createTrainPlan(CreateTrainPlanCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        // TODO: KTX 빈도 제한을 추가하여야 합니다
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
                .sequence(lastSequence + 10000d)
                .trainType(command.trainType())
                .departureStation(startStation)
                .arrivalStation(endStation)
                .departureTime(command.departTime())
                .arrivalTime(command.arriveTime())
                .build();
        planRepository.save(trainPlan);

        return new CreateTrainPlanResult(trainPlan.getId());
    }

    @Transactional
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

    @Transactional
    public void updateCustomPlan(UpdateCustomPlanCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(requesterId);

        Plan plan = planRepository.findByIdAndIsDeletedFalse(command.id())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, command.id().toString()));
        if (!(plan instanceof CustomPlan customPlan)) {
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST_INVALID_PLAN_TYPE);
        }

        customPlan.updateTime(requester, command.startTime());    // TODO: 시간 수정이 가능한지 확인
        customPlan.updateTitle(command.title(), requester);
        customPlan.updateContent(command.content(), requester);
        if (!customPlan.getAddress().equals(command.address())) {
            customPlan.updateAddress(command.address(), requester);
            setLatLng(customPlan, requester);
        }

        // TODO: 기존 주소 변경 시 위경도 조회 및 수정
    }

    @Transactional(readOnly = true)
    public SearchClosestPlanResult searchClosestPlan() {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Plan plan = planRepository.findClosestByScheduleOwnerAndDateTime(requesterId, LocalDate.now(), LocalTime.now())
                .orElse(null);

        return SearchClosestPlanResult.from(plan);
    }

    @Transactional
    public void deletePlan(Long planId) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(userId);

        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, planId.toString()));

        plan.delete(requester);
    }

    private void setLatLng(CustomPlan customPlan, Member requester) {
        TransformCoordinateResult result = addressService.transformAddressToCoordinate(customPlan.getAddress());

        customPlan.updateLatitude(result.latitude(), requester);
        customPlan.updateLongitude(result.longitude(), requester);
    }
}
