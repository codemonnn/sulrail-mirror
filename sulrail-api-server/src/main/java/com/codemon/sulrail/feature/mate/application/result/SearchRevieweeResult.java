package com.codemon.sulrail.feature.mate.application.result;

import com.codemon.sulrail.feature.chat.domain.Participant;
import com.codemon.sulrail.feature.member.domain.Member;

import java.util.List;

public record SearchRevieweeResult(
        List<MemberResult> reviewees
) {
    public static SearchRevieweeResult from(List<Participant> participants) {
        return new SearchRevieweeResult(participants.stream().map(p -> MemberResult.from(p.getMember())).toList());
    }
    public record MemberResult(
        Long id,
        String nickname,
        String profile
    ) {
        public static MemberResult from(Member member) {
            return new MemberResult(member.getId(), member.getNickname(), member.getProfile());
        }
    }
}
