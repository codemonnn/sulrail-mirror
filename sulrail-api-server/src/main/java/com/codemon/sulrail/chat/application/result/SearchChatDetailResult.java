package com.codemon.sulrail.chat.application.result;

import com.codemon.sulrail.chat.domain.ChatRoom;
import com.codemon.sulrail.chat.domain.ChatRoomType;
import com.codemon.sulrail.chat.domain.Participant;

import java.time.LocalDate;
import java.util.List;

public record SearchChatDetailResult(
        Long id,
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
                chatRoom.getMateRecruitment().getId(),
                title,
                chatRoom.getChatRoomType(),
                chatRoom.getMateRecruitment().getStartPlan().getDate(),
                chatRoom.getMateRecruitment().getEndPlan().getDate(),
                isHost,
                isScheduled == null ? null : (isHost || isScheduled),  // 동행의 주인인 경우 isScheduled가 항상 참
                isReviewed,
                isAccept,
                chatRoom.getMateRecruitment().getImage(),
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
