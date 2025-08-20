package com.codemon.sulrail.feature.schedule.application;

import com.codemon.sulrail.feature.chat.domain.Participant;
import com.codemon.sulrail.feature.chat.persistencce.ParticipantRepository;
import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.feature.mate.domain.MateRecruitment;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.feature.schedule.persistence.GuestScheduleRepository;
import com.codemon.sulrail.feature.schedule.persistence.PlanRepository;
import com.codemon.sulrail.feature.schedule.persistence.ScheduleQueryRepository;
import com.codemon.sulrail.feature.schedule.persistence.ScheduleRepository;
import com.codemon.sulrail.feature.schedule.application.command.CreateScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.command.SearchGuestScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.command.SearchScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.result.CreateScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.SearchGuestScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.SearchScheduleDetailResult;
import com.codemon.sulrail.feature.schedule.application.result.SearchScheduleResult;
import com.codemon.sulrail.feature.schedule.domain.GuestSchedule;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import com.codemon.sulrail.feature.schedule.domain.Schedule;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final MemberRepository memberRepository;
    private final PlanRepository planRepository;
    private final ScheduleQueryRepository scheduleQueryRepository;
    private final ParticipantRepository participantRepository;
    private final GuestScheduleRepository guestScheduleRepository;

    @Transactional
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

    // TODO: 상속 N+1 해결
    @Transactional(readOnly = true)
    public SearchScheduleDetailResult searchScheduleDetail(Long scheduleId) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Schedule schedule = scheduleRepository.findWithOwnerByIdAndIsDeletedFalse(scheduleId)
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, scheduleId.toString()));

        if (!schedule.getOwner().getId().equals(requesterId)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN_NOT_OWNER);
        }

        List<Plan> plans = planRepository.findAllByScheduleAndIsDeletedFalseOrderByDateAscSequenceAsc(schedule);

        return SearchScheduleDetailResult.of(schedule, plans);
    }

    @Transactional
    public void deleteSchedule(Long scheduleId) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member member = memberRepository.getReferenceById(userId);
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, scheduleId.toString()));

        schedule.delete(member);
    }

    @Transactional
    public void insertMateToScheduleOfGuest(Long scheduleId, Long mateRecruitmentId) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Participant participant = participantRepository.findGuestWithMateByMemberIdAndMateRecruitmentId(requesterId, mateRecruitmentId)
                .orElseThrow(() -> new SulrailException(MateErrorCode.FORBIDDEN_NOT_GUEST));

        Schedule schedule = scheduleRepository.findWithOwnerByIdAndIsDeletedFalse(scheduleId)
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, scheduleId.toString()));
        if (!schedule.getOwner().getId().equals(requesterId)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN_NOT_OWNER);
        }

        Boolean exist = guestScheduleRepository.existsByMateRecruitmentAndScheduleOwner(participant.getChatRoom().getMateRecruitment(), schedule.getOwner());
        if (exist) {
            throw new SulrailException(ScheduleErrorCode.CONFLICT_ALREADY_INSERTED_MATE);
        }

        GuestSchedule guestSchedule = new GuestSchedule(schedule, participant.getChatRoom().getMateRecruitment());

        guestScheduleRepository.save(guestSchedule);
    }

    @Transactional(readOnly = true)
    public SearchGuestScheduleResult searchGuestSchedule(SearchGuestScheduleCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Schedule schedule = scheduleRepository.findWithOwnerByIdAndIsDeletedFalse(command.scheduleId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, command.scheduleId().toString()));

        if (!schedule.getOwner().getId().equals(requesterId)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN_NOT_OWNER);
        }

        List<GuestSchedule> guestSchedules = guestScheduleRepository.findAllByScheduleAndDate(schedule, command.date());
        Map<MateRecruitment, List<Plan>> mateToPlans = findAllPlans(guestSchedules, command.date());

        return SearchGuestScheduleResult.from(mateToPlans);
    }

    private Map<MateRecruitment, List<Plan>> findAllPlans(List<GuestSchedule> guestSchedules, LocalDate date) {
        Map<MateRecruitment, List<Plan>> mateToPlans = new HashMap<>();
        for (GuestSchedule guestSchedule : guestSchedules) {
            MateRecruitment mate = guestSchedule.getMateRecruitment();

            List<Plan> plans = planRepository.findAllByMateRecruitmentAndIsDeletedFalseAndDateOrderBySequenceAsc(
                    mate.getStartPlan().getSchedule(), date, mate.getEndPlan().getSequence());

            mateToPlans.put(mate, plans);
        }

        return mateToPlans;
    }
}
