package com.codemon.sulrail.schedule.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.schedule.application.command.CreateScheduleCommand;
import com.codemon.sulrail.schedule.application.result.CreateScheduleResult;
import com.codemon.sulrail.schedule.domain.Schedule;
import com.codemon.sulrail.schedule.persistence.ScheduleRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final MemberRepository memberRepository;

    public CreateScheduleResult createSchedule(CreateScheduleCommand createScheduleCommand) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member member = memberRepository.getReferenceById(userId);

        Schedule schedule = Schedule.builder()
                .owner(member)
                .title(createScheduleCommand.title())
                .startDate(createScheduleCommand.startDate())
                .endDate(createScheduleCommand.endDate())
                .aiCreated(false)
                .build();
        scheduleRepository.save(schedule);
        return new CreateScheduleResult(schedule.getId());
    }
}
