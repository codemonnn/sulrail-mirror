package com.codemon.sulrail.chat.application;

import com.codemon.sulrail.chat.application.command.CreateApplyChatRoomCommand;
import com.codemon.sulrail.chat.application.command.InviteMateRoomCommand;
import com.codemon.sulrail.chat.application.command.SearchChatRoomCommand;
import com.codemon.sulrail.chat.application.result.SearchChatRoomIdsResult;
import com.codemon.sulrail.chat.application.result.SearchChatRoomResult;
import com.codemon.sulrail.chat.domain.ChatRoom;
import com.codemon.sulrail.chat.domain.ChatRoomType;
import com.codemon.sulrail.chat.domain.Participant;
import com.codemon.sulrail.chat.persistencce.ChatRoomQueryRepository;
import com.codemon.sulrail.chat.persistencce.ChatRoomRepository;
import com.codemon.sulrail.chat.persistencce.ParticipantRepository;
import com.codemon.sulrail.chat.persistencce.po.ChatRoomPo;
import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.exception.code.MemberErrorCode;
import com.codemon.sulrail.mate.domain.MateRecruitment;
import com.codemon.sulrail.mate.persistence.MateRecruitmentRepository;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatService {
    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomQueryRepository chatRoomQueryRepository;
    private final ParticipantRepository participantRepository;
    private final MemberRepository memberRepository;
    private final MateRecruitmentRepository mateRecruitmentRepository;

    public void createApplyChatRoom(CreateApplyChatRoomCommand command) {
        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdWithHost(command.mateRecruitmentId())
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, command.mateRecruitmentId().toString()));
        Member host = mateRecruitment.getStartPlan().getSchedule().getOwner();
        Member applier = memberRepository.findById(command.applierId())
                .orElseThrow(() -> new SulrailException(MemberErrorCode.NOT_FOUND_MEMBER_ID, command.applierId().toString()));

        Optional<ChatRoom> existingRoom = chatRoomRepository.findApplyChatRoomByRecruitmentAndParticipants(mateRecruitment, List.of(host, applier));
        if (existingRoom.isPresent()) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_ALREADY_APPLY);
        }

        ChatRoom chatRoom = new ChatRoom(mateRecruitment, ChatRoomType.APPLY, "TEMP 신청 채팅");

        Participant participant = new Participant(chatRoom, host);
        Participant participant1 = new Participant(chatRoom, applier);

        chatRoomRepository.save(chatRoom);
        participantRepository.saveAll(List.of(participant, participant1));
    }

    public void inviteToMateRoom(InviteMateRoomCommand command) {
        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdWithHost(command.mateRecruitmentId())
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, command.mateRecruitmentId().toString()));
        Member guest = memberRepository.getReferenceById(command.guestId());

        ChatRoom chatRoom = chatRoomRepository.findRoomByMateRecruitmentAndChatRoomType(mateRecruitment, ChatRoomType.MATE)
                .orElse(createChatRoom(mateRecruitment, ChatRoomType.MATE));

        inviteToChatRoom(chatRoom, mateRecruitment.getStartPlan().getSchedule().getOwner());
        inviteToChatRoom(chatRoom, guest);
    }

    @Transactional(readOnly = true)
    public SearchChatRoomResult searchChatRoom(SearchChatRoomCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member member = memberRepository.getReferenceById(requesterId);

        List<ChatRoomPo> chatRoomPos = chatRoomQueryRepository.findAllChatRooms(member, command.chatRoomType());

        return SearchChatRoomResult.of(chatRoomPos);
    }

    @Transactional(readOnly = true)
    public SearchChatRoomIdsResult searchChatRoomIds() {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Member member = memberRepository.getReferenceById(userId);

        List<ChatRoom> chatRooms = chatRoomRepository.findAllByMember(member);

        return SearchChatRoomIdsResult.of(chatRooms);
    }

    private ChatRoom createChatRoom(MateRecruitment mateRecruitment, ChatRoomType chatRoomType) {
        ChatRoom chatRoom = new ChatRoom(mateRecruitment, chatRoomType, mateRecruitment.getTitle());

        chatRoomRepository.save(chatRoom);

        return chatRoom;
    }

    private Boolean inviteToChatRoom(ChatRoom chatRoom, Member member) {
        Optional<Participant> existingParticipant = participantRepository.findByMemberAndChatRoom(member, chatRoom);
        if (existingParticipant.isPresent()) {
            return false;
        }

        Participant participant = new Participant(chatRoom, member);
        participantRepository.save(participant);

        return true;
    }
}
