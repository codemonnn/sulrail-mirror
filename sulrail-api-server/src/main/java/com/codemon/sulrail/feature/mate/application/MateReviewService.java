package com.codemon.sulrail.feature.mate.application;

import com.codemon.sulrail.feature.chat.domain.Participant;
import com.codemon.sulrail.feature.chat.persistencce.ParticipantRepository;
import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.exception.code.MemberErrorCode;
import com.codemon.sulrail.feature.mate.application.command.CreateMateReviewCommand;
import com.codemon.sulrail.feature.mate.application.result.SearchRevieweeResult;
import com.codemon.sulrail.feature.mate.persistence.MateRecruitmentRepository;
import com.codemon.sulrail.feature.mate.persistence.MateReviewRepository;
import com.codemon.sulrail.feature.mate.domain.MateRecruitment;
import com.codemon.sulrail.feature.mate.domain.MateReview;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class MateReviewService {
    private final MateRecruitmentRepository mateRecruitmentRepository;
    private final ParticipantRepository participantRepository;
    private final MateReviewRepository mateReviewRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public void createReviews(CreateMateReviewCommand command) {
        Long reviewerId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Participant reveiwerParticipant = participantRepository.findMateByMateRecruitmentIdAndMemberIdAndIsLeftFalse(command.mateRecruitmentId(), reviewerId)
                .orElseThrow(() -> new SulrailException(MateErrorCode.FORBIDDEN_NOT_PARTICIPANT));
        if (reveiwerParticipant.getDoneReview()) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_DONE_MATE_REVIEW);
        }

        Member reviewer = memberRepository.getReferenceById(reviewerId);

        Set<Long> revieweeIds = command.mateReview().stream()
                .map(CreateMateReviewCommand.MateReview::revieweeId)
                .collect(Collectors.toSet());

        Map<Long, Member> revieweeMap = memberRepository.findAllById(revieweeIds).stream()
                .collect(Collectors.toMap(Member::getId, Function.identity()));

        List<MateReview> entities = new ArrayList<>(command.mateReview().size());
        for (CreateMateReviewCommand.MateReview m : command.mateReview()) {
            Member reviewee = Optional.ofNullable(revieweeMap.get(m.revieweeId()))
                    .orElseThrow(() -> new SulrailException(MemberErrorCode.NOT_FOUND_MEMBER_ID));

            MateReview review = MateReview.builder()
                    .reviewer(reviewer)
                    .reviewee(reviewee)
                    .rating(m.rating())
                    .content(m.content())
                    .build();
            entities.add(review);

            updateSulrailSpeed(reviewee, m.rating());
        }

        mateReviewRepository.saveAll(entities);
        reveiwerParticipant.doReview();
    }

    @Transactional(readOnly = true)
    public SearchRevieweeResult searchRevieweeResult(Long mateRecruitmentId) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdAndIsDeletedFalse(mateRecruitmentId)
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, mateRecruitmentId.toString()));

        Participant participant = participantRepository.findMateByMateRecruitmentIdAndMemberIdAndIsLeftFalse(mateRecruitment.getId(), requesterId)
                .orElseThrow(() -> new SulrailException(MateErrorCode.FORBIDDEN_NOT_PARTICIPANT));
        if (participant.getDoneReview()) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_DONE_MATE_REVIEW);
        }

        List<Participant> participants = participantRepository.findAllReviewees(mateRecruitmentId, requesterId);

        return SearchRevieweeResult.from(participants);
    }

    /**
     * 설레일 시속: new = old * 0.95 + score(rating) * 0.05
     */
    private void updateSulrailSpeed(Member reviewee, Short rating) {
        Integer score = mapRatingToScore(rating);
        if (score == null) {
            return;
        }

        double old = reviewee.getSulrailSpeed();
        double updated = old * 0.95 + score * 0.05;

        reviewee.updateSulrailSpeed(updated);
    }

    private Integer mapRatingToScore(Short rating) {
        return switch (rating) {
            case 1 -> 0;
            case 2 -> 150;
            case 3 -> 300;
            default -> null;
        };
    }
}
