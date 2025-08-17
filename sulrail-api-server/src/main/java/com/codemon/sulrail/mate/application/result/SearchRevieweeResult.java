package com.codemon.sulrail.mate.application.result;

import com.codemon.sulrail.chat.domain.Participant;
import com.codemon.sulrail.member.domain.Member;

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
