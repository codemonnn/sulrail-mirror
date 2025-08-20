package com.codemon.sulrail.feature.mate.application;

import com.codemon.sulrail.feature.chat.application.ChatService;
import com.codemon.sulrail.feature.chat.application.command.CreateApplyChatRoomCommand;
import com.codemon.sulrail.feature.chat.application.command.InviteMateRoomCommand;
import com.codemon.sulrail.feature.chat.domain.Participant;
import com.codemon.sulrail.feature.chat.persistencce.ChatRoomRepository;
import com.codemon.sulrail.feature.chat.persistencce.ParticipantRepository;
import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.exception.code.MemberErrorCode;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.feature.mate.application.command.AcceptApplicationCommand;
import com.codemon.sulrail.feature.mate.application.command.BookmarkMateCommand;
import com.codemon.sulrail.feature.mate.application.command.CancelBookmarkCommand;
import com.codemon.sulrail.feature.mate.application.command.EditMateRecruitmentCommand;
import com.codemon.sulrail.feature.mate.application.command.RecruitMateCommand;
import com.codemon.sulrail.feature.mate.application.command.SearchMateRecruitmentCommand;
import com.codemon.sulrail.feature.mate.application.result.MateDashboardResult;
import com.codemon.sulrail.feature.mate.application.result.SearchMateRecruitmentDetailResult;
import com.codemon.sulrail.feature.mate.application.result.SearchMateRecruitmentPlanResult;
import com.codemon.sulrail.feature.mate.application.result.SearchMateRecruitmentResult;
import com.codemon.sulrail.feature.mate.persistence.BookmarkRepository;
import com.codemon.sulrail.feature.mate.persistence.MateQueryRepository;
import com.codemon.sulrail.feature.mate.persistence.MateRecruitmentRepository;
import com.codemon.sulrail.feature.mate.persistence.po.MateRecruitmentPo;
import com.codemon.sulrail.feature.mate.domain.Bookmark;
import com.codemon.sulrail.feature.mate.domain.BookmarkId;
import com.codemon.sulrail.feature.mate.domain.GenderFilter;
import com.codemon.sulrail.feature.mate.domain.MateRecruitment;
import com.codemon.sulrail.feature.member.domain.Gender;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import com.codemon.sulrail.feature.schedule.persistence.PlanRepository;
import com.codemon.sulrail.feature.schedule.persistence.ScheduleQueryRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class MateService {
    private final ChatService chatService;
    private final MateRecruitmentRepository mateRecruitmentRepository;
    private final MateQueryRepository mateQueryRepository;
    private final PlanRepository planRepository;
    private final ScheduleQueryRepository scheduleQueryRepository;
    private final MemberRepository memberRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final ParticipantRepository participantRepository;
    private final BookmarkRepository bookmarkRepository;

    private String mateImagePath = "https://i13d105.p.ssafy.io/images/mate/";

    @Transactional
    public void recruitMate(RecruitMateCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Plan start = planRepository.findByIdAndIsDeletedFalseWithScheduleAndMember(command.startPlanId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, command.startPlanId().toString()));
        Plan end = planRepository.findByIdAndIsDeletedFalseWithScheduleAndMember(command.endPlanId())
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
                .image(mateImagePath + "1.jpg")   // TODO: 이미지 랜덤 생성
                .build();

        mateRecruitmentRepository.save(mateRecruitment);
    }

    @Transactional(readOnly = true)
    public SearchMateRecruitmentResult searchRecruitment(SearchMateRecruitmentCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Member requester = memberRepository.findById(userId)
                .orElseThrow(() -> new SulrailException(MemberErrorCode.NOT_FOUND_MEMBER_ID, userId.toString()));

        Slice<MateRecruitmentPo> result = mateQueryRepository.searchMateRecruitment(command, requester);
        Map<Long, List<String>> scheduleToRegions = scheduleQueryRepository.findRegionNamesByScheduleIds(
                result.getContent().stream().map((po) -> po.mateRecruitment().getStartPlan().getSchedule().getId()).toList()
        );

        return SearchMateRecruitmentResult.of(result.getContent(), scheduleToRegions, result.hasNext());
    }

    @Transactional(readOnly = true)
    public SearchMateRecruitmentDetailResult searchDetail(Long id) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdAndIsDeletedFalseWithHost(id)
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, id.toString()));
        Member host = mateRecruitment.getStartPlan().getSchedule().getOwner();

        List<Member> guests = participantRepository.findAllGuestByMateRecruitment(mateRecruitment).stream()
                .map(Participant::getMember)
                .toList();
        Map<Long, List<String>> scheduleToRegions = scheduleQueryRepository.findRegionNamesByScheduleIds(
                List.of(mateRecruitment.getStartPlan().getSchedule().getId())
        );
        Boolean existingBookmark = bookmarkRepository.existsById(new BookmarkId(requesterId, id));

        Boolean isApplied = participantRepository.findApplicantWithMemberAndMateRecruitment(requesterId, mateRecruitment.getId()).isPresent();

        return SearchMateRecruitmentDetailResult.of(mateRecruitment, existingBookmark, isApplied, host, guests, scheduleToRegions.get(mateRecruitment.getStartPlan().getSchedule().getId()));
    }

    @Transactional(readOnly = true)
    public SearchMateRecruitmentPlanResult searchPlanOfMateRecruitment(Long mateRecruitmentId) {
        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdAndIsDeletedFalseWithHost(mateRecruitmentId)
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, mateRecruitmentId.toString()));

        List<Plan> plans = planRepository.findAllByMateRecruitmentOrderByDateAscSequenceAsc(
                mateRecruitment.getStartPlan().getSchedule(),
                mateRecruitment.getStartPlan().getDate(),
                mateRecruitment.getEndPlan().getDate(),
                mateRecruitment.getStartPlan().getSequence(),
                mateRecruitment.getEndPlan().getSequence());

        return SearchMateRecruitmentPlanResult.from(plans);
    }

    @Transactional
    public void editMateRecruitment(EditMateRecruitmentCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdAndIsDeletedFalseWithHost(command.id())
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, command.id().toString()));

        if (mateRecruitment.getStartPlan().getSchedule().getOwner().getId().equals(requesterId)) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_RECRUITMENT_NOT_MINE);
        }

        Plan start = planRepository.findByIdAndIsDeletedFalseWithScheduleAndMember(command.startPlanId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, command.startPlanId().toString()));
        Plan end = planRepository.findByIdAndIsDeletedFalseWithScheduleAndMember(command.endPlanId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_PLAN_ID, command.endPlanId().toString()));

        List<Participant> existingParticipants = participantRepository.findAllByMateRecruitment(mateRecruitment);
        for (Participant participant : existingParticipants) {
            if (participant.getMember().getGender().equals(Gender.MALE) && command.genderFilter() == GenderFilter.FEMALE
                    || participant.getMember().getGender().equals(Gender.FEMALE) && command.genderFilter() == GenderFilter.MALE) {
                throw new SulrailException(MateErrorCode.CONFLICT_GENDER_FILTER);
            }

            if (participant.getMember().getAge() < command.minimumAgeFilter() || participant.getMember().getAge() > command.maximumAgeFilter()) {
                throw new SulrailException(MateErrorCode.CONFLICT_AGE_FILTER);
            }
        }

        mateRecruitment.editPlan(start, end);
        mateRecruitment.editGenderFilter(command.genderFilter());
        mateRecruitment.editAgeFilter(command.minimumAgeFilter(), command.maximumAgeFilter());
        mateRecruitment.editTitle(command.title());
        mateRecruitment.editContent(command.content());
        mateRecruitment.editBudget(command.budget());
        mateRecruitment.editMaximumPeople(command.maximumPeople());
    }

    @Transactional
    public void bookmark(BookmarkMateCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdAndIsDeletedFalse(command.id())
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, command.id().toString()));

        Bookmark bookmark = new Bookmark(requesterId, mateRecruitment.getId());

        bookmarkRepository.save(bookmark);
    }

    @Transactional
    public void cancelBookmark(CancelBookmarkCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        bookmarkRepository.deleteById(new BookmarkId(requesterId, command.mateRecruitmentId()));
    }

    @Transactional
    public Long apply(Long mateRecruitmentId) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdAndIsDeletedFalseWithHost(mateRecruitmentId)
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, mateRecruitmentId.toString()));

        Member host = mateRecruitment.getStartPlan().getSchedule().getOwner();
        Member requester = memberRepository.getReferenceById(requesterId);

        if (requester.getAge() < mateRecruitment.getMinimumAgeFilter()
                || requester.getAge() > mateRecruitment.getMaximumAgeFilter()
                || requester.getGender() == Gender.MALE && mateRecruitment.getGenderFilter() == GenderFilter.FEMALE
                || requester.getGender() == Gender.FEMALE && mateRecruitment.getGenderFilter() == GenderFilter.MALE) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_MATE_RECRUITMENT);
        }

        if (host.getId().equals(requester.getId())) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_APPLY_TO_MINE);
        }

        if (mateRecruitment.getIsClosed()) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_RECRUITMENT_CLOSE);
        }

        CreateApplyChatRoomCommand command = new CreateApplyChatRoomCommand(mateRecruitmentId, requesterId);
        Long chatRoomId = chatService.createApplyChatRoom(command);

        return chatRoomId;
    }

    @Transactional
    public Long acceptApplication(AcceptApplicationCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdAndIsDeletedFalseWithHost(command.mateRecruitmentId())
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, command.mateRecruitmentId().toString()));

        Member host = mateRecruitment.getStartPlan().getSchedule().getOwner();
        if (!host.getId().equals(requesterId)) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_RECRUITMENT_NOT_MINE);
        }

        Member guest = memberRepository.getReferenceById(command.mateId());
        chatRoomRepository.findApplyChatRoomByRecruitmentAndParticipants(mateRecruitment, List.of(host, guest))
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_APPLICATION));


        Boolean isAccept = participantRepository.existsMateByMemberAndMateRecruitment(command.mateId(), command.mateRecruitmentId());
        if (isAccept) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_ALREADY_ACCEPT);
        }

        mateRecruitment.fillSeat();
        Long chatRoomId = chatService.inviteToMateRoom(new InviteMateRoomCommand(mateRecruitment.getId(), guest.getId()));

        return chatRoomId;
    }

    @Transactional(readOnly = true)
    public MateDashboardResult getMateDashboard() {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Member member = memberRepository.findByIdAndIsDeletedFalse(requesterId)
                .orElseThrow(() -> new SulrailException(MemberErrorCode.NOT_FOUND_MEMBER_ID, requesterId.toString()));

        Integer totalGuest = mateRecruitmentRepository.countGuest(requesterId);
        Integer totalHost = mateRecruitmentRepository.countHost(requesterId);
        Integer application = participantRepository.countCurrentApplication(requesterId);

        Pageable topNPageable = PageRequest.of(0, 5);
        List<MateRecruitmentPo> recentPostings = mateRecruitmentRepository.findTopByOrderByCreatedAtDesc(member.getId(), member.getAge(), GenderFilter.valueOf(member.getGender().name()), topNPageable);
        List<MateRecruitmentPo> soonStartings = mateRecruitmentRepository.findTopByOrderByStartDateDesc(member.getId(), member.getAge(), GenderFilter.valueOf(member.getGender().name()), topNPageable);

        return MateDashboardResult.of(totalGuest, totalHost, application, recentPostings, soonStartings);
    }
}
