package com.codemon.sulrail.chat.application.result;

import com.codemon.sulrail.chat.domain.ChatRoom;
import com.codemon.sulrail.chat.domain.ChatRoomType;
import com.codemon.sulrail.chat.domain.Participant;
import com.codemon.sulrail.member.domain.Member;

import java.time.LocalDate;
import java.util.List;

public record SearchChatDetailResult(
        Long id,
        String	title,
        ChatRoomType type,
        LocalDate startDate,
        LocalDate endDate,
        Boolean isHost,
        Boolean isScheduled,
        Boolean isReviewed,
        List<MemberResult> participants
) {
    public static SearchChatDetailResult of(ChatRoom chatRoom, List<Participant> participants, Member requester) {
        return new SearchChatDetailResult(
                chatRoom.getId(),
                chatRoom.getTitle(),
                chatRoom.getChatRoomType(),
                chatRoom.getMateRecruitment().getStartPlan().getDate(),
                chatRoom.getMateRecruitment().getEndPlan().getDate(),
                chatRoom.getMateRecruitment().getStartPlan().getSchedule().getOwner().equals(requester),
                false,
                false,
                participants.stream().map(MemberResult::from).toList()
        );
    }

    public record MemberResult(
            Long id,
            String nickname,
            String profile
    ) {
        public static MemberResult from(Participant participant) {
            return new MemberResult(
                    participant.getMember().getId(),
                    participant.getMember().getNickname(),
                    participant.getMember().getProfile()
            );
        }
    }
}
