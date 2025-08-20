package com.codemon.sulrail.feature.member.application.result;

import com.codemon.sulrail.feature.member.domain.Gender;
import com.codemon.sulrail.feature.mate.domain.MateReview;
import com.codemon.sulrail.feature.member.domain.Member;

import java.time.LocalDate;
import java.util.List;

public record SearchMemberResult(
        String username,
        String phone,
        String profile,
        String nickname,
        Gender gender,
        LocalDate birthDate,
        String introduction,
        String mbti,
        Double sulrailSpeed,
        List<MateReviewResult> mateReviews
) {
    public record MateReviewResult (
            Short rating,
            String content
    ) {
        public static MateReviewResult from(MateReview mateReview) {
            return new MateReviewResult(mateReview.getRating(), mateReview.getContent());
        }
    }

    public static SearchMemberResult from(Member member, Boolean masking) {
        String username = masking ? null : member.getUsername();
        String phone = masking ? null : member.getPhone();

        return new SearchMemberResult(
                username, phone,
                member.getProfile(), member.getNickname(), member.getGender(), member.getBirthDate(),
                member.getIntroduction(), member.getMbti(),
                member.getSulrailSpeed(),
                member.getReceivedReviews().stream().map(MateReviewResult::from).toList());
    }
}
