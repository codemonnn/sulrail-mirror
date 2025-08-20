package com.codemon.sulrail.feature.chat.presentation.response;

import com.codemon.sulrail.feature.chat.application.result.SearchChatDetailResult;
import com.codemon.sulrail.feature.chat.domain.ChatRoomType;

import java.time.LocalDate;
import java.util.List;

public record SearchChatDetailResponse(
        Boolean success,
        String title,
        ChatRoomType type,
        Boolean isHost,
        Boolean isScheduled,
        Boolean isReviewed,
        Boolean isAccept,
        MateRecruitment mateRecruitment,
        List<Member> participants
) {
    public static SearchChatDetailResponse from(SearchChatDetailResult result) {
        return new SearchChatDetailResponse(
                true,
                result.title(),
                result.type(),
                result.isHost(),
                result.isScheduled(),
                result.isReviewed(),
                result.isAccept(),
                MateRecruitment.from(result.mateRecruitment()),
                result.participants().stream().map(Member::from).toList()
        );
    }

    public record MateRecruitment(
            Long id,
            String title,
            LocalDate startDate,
            LocalDate endDate,
            String image
    ) {
        public static MateRecruitment from(SearchChatDetailResult.MateRecruitmentResult result) {
            return new MateRecruitment(
                    result.id(),
                    result.title(),
                    result.startDate(),
                    result.endDate(),
                    result.image()
            );
        }
    }

    public record Member(
            Long id,
            String nickname,
            String profile
    ) {
        static Member from(SearchChatDetailResult.MemberResult result) {
            return new Member(result.id(), result.nickname(), result.profile());
        }

    }
}
