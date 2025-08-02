package com.codemon.sulrail.mate.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.mate.application.command.RecruitMateCommand;
import com.codemon.sulrail.mate.application.command.SearchMateRecruitmentCommand;
import com.codemon.sulrail.mate.application.result.SearchMateRecruitmentResult;
import com.codemon.sulrail.mate.domain.MateRecruitment;
import com.codemon.sulrail.mate.persistence.MateQueryRepository;
import com.codemon.sulrail.mate.persistence.MateRecruitmentRepository;
import com.codemon.sulrail.schedule.domain.Plan;
import com.codemon.sulrail.schedule.persistence.PlanRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class MateService {
    private final MateRecruitmentRepository mateRecruitmentRepository;
    private final MateQueryRepository mateQueryRepository;
    private final PlanRepository planRepository;

    public void recruitMate(RecruitMateCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Plan start = planRepository.findByIdWithScheduleAndMember(command.startPlanId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, command.startPlanId().toString()));
        Plan end = planRepository.findByIdWithScheduleAndMember(command.endPlanId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, command.endPlanId().toString()));

        if (!start.getSchedule().getId().equals(end.getSchedule().getId())) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_SCHEDULE);
        }

        if (!start.getSchedule().getOwner().getId().equals(userId)) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_SCHEDULE);
        }

        // TODO: START -> END 순서가 올바른지, 기존 동행과 겹치지 않는지 확인

        MateRecruitment mateRecruitment = MateRecruitment.builder()
                .title(command.title())
                .content(command.content())
                .startPlan(start)
                .endPlan(end)
                .maximumPeople(command.maximumPeople())
                .genderFilter(command.genderFilter())
                .minimumAgeFilter(command.minimumAgeFilter())
                .maximumAgeFilter(command.maximumAgeFilter())
                .budget(command.budget())
                .style(command.mateStyle())
                .build();

        mateRecruitmentRepository.save(mateRecruitment);
    }

    @Transactional(readOnly = true)
    public SearchMateRecruitmentResult searchRecruitment(SearchMateRecruitmentCommand command) {
        Slice<MateRecruitment> mateRecruitments = mateQueryRepository.searchMateRecruitment(command);

        return SearchMateRecruitmentResult.of(mateRecruitments.getContent(), mateRecruitments.hasNext());
    }
}
