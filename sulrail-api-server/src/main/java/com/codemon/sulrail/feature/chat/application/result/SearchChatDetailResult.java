package com.codemon.sulrail.feature.chat.application.result;

import com.codemon.sulrail.feature.chat.domain.ChatRoom;
import com.codemon.sulrail.feature.chat.domain.ChatRoomType;
import com.codemon.sulrail.feature.chat.domain.Participant;
import com.codemon.sulrail.feature.mate.domain.MateRecruitment;

import java.time.LocalDate;
import java.util.List;

public record SearchChatDetailResult(
        Long id,
        String	title,
        ChatRoomType type,
        Boolean isHost,
        Boolean isScheduled,
        Boolean isReviewed,
        Boolean isAccept,
        MateRecruitmentResult mateRecruitment,
        List<MemberResult> participants
) {
    public static SearchChatDetailResult applyChatOf(ChatRoom chatRoom, List<Participant> participants, Participant requester, String title, Boolean isAccept) {
        return SearchChatDetailResult.of(chatRoom, participants, requester, title, null, null, isAccept);
    }

    public static SearchChatDetailResult mateChatOf(ChatRoom chatRoom, List<Participant> participants, Participant requester, Boolean isScheduled) {
        return SearchChatDetailResult.of(chatRoom, participants, requester, chatRoom.getTitle(), isScheduled, requester.getDoneReview(), null);
    }

    public static SearchChatDetailResult of(ChatRoom chatRoom, List<Participant> participants, Participant requester, String title,
                                            Boolean isScheduled, Boolean isReviewed, Boolean isAccept) {
        boolean isHost = chatRoom.getMateRecruitment().getStartPlan().getSchedule().getOwner().equals(requester.getMember());

        return new SearchChatDetailResult(
                chatRoom.getId(),
                title,
                chatRoom.getChatRoomType(),
                isHost,
                isScheduled == null ? null : (isHost || isScheduled),  // 동행의 주인인 경우 isScheduled가 항상 참
                isReviewed,
                isAccept,
                MateRecruitmentResult.from(chatRoom.getMateRecruitment()),
                participants.stream().map(MemberResult::from).toList()
        );
    }

    public record MateRecruitmentResult(
            Long id,
            String title,
            LocalDate startDate,
            LocalDate endDate,
            String image
    ) {
        public static MateRecruitmentResult from(MateRecruitment mateRecruitment) {
            return new MateRecruitmentResult(
                    mateRecruitment.getId(),
                    mateRecruitment.getTitle(),
                    mateRecruitment.getStartPlan().getDate(),
                    mateRecruitment.getEndPlan().getDate(),
                    mateRecruitment.getImage()
            );
        }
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
