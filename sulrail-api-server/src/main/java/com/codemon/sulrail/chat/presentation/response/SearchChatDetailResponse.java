package com.codemon.sulrail.chat.presentation.response;

import com.codemon.sulrail.chat.application.result.SearchChatDetailResult;
import com.codemon.sulrail.chat.domain.ChatRoomType;

import java.time.LocalDate;
import java.util.List;

public record SearchChatDetailResponse(
        Boolean success,
        Long mateRecruitmentId,
        String	title,
        ChatRoomType type,
        LocalDate startDate,
        LocalDate endDate,
        Boolean isHost,
        Boolean isScheduled,
        Boolean isReviewed,
        Boolean isAccept,
        String image,
        List<Member> participants
) {
    public static SearchChatDetailResponse from(SearchChatDetailResult result) {
        return new SearchChatDetailResponse(
                true,
                result.mateRecruitmentId(),
                result.title(),
                result.type(),
                result.startDate(),
                result.endDate(),
                result.isHost(),
                result.isScheduled(),
                result.isReviewed(),
                result.isAccept(),
                result.image(),
                result.participants().stream().map(Member::from).toList()
        );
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
