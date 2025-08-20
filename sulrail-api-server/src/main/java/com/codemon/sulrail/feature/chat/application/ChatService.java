package com.codemon.sulrail.feature.chat.application;

import com.codemon.sulrail.feature.chat.application.command.CreateApplyChatRoomCommand;
import com.codemon.sulrail.feature.chat.application.command.CreateChatMessageCommand;
import com.codemon.sulrail.feature.chat.application.command.InviteMateRoomCommand;
import com.codemon.sulrail.feature.chat.application.command.EditChatRoomCommand;
import com.codemon.sulrail.feature.chat.application.command.SearchChatMessageCommand;
import com.codemon.sulrail.feature.chat.application.command.SearchChatRoomCommand;
import com.codemon.sulrail.feature.chat.application.result.SearchChatDetailResult;
import com.codemon.sulrail.feature.chat.application.result.SearchChatMessageResult;
import com.codemon.sulrail.feature.chat.application.result.SearchChatRoomIdsResult;
import com.codemon.sulrail.feature.chat.application.result.SearchChatRoomResult;
import com.codemon.sulrail.feature.chat.domain.ChatMessage;
import com.codemon.sulrail.feature.chat.domain.ChatRoom;
import com.codemon.sulrail.feature.chat.domain.ChatRoomType;
import com.codemon.sulrail.feature.chat.domain.MessageType;
import com.codemon.sulrail.feature.chat.domain.Participant;
import com.codemon.sulrail.feature.chat.domain.Subscription;
import com.codemon.sulrail.feature.chat.persistencce.ChatMessageRepository;
import com.codemon.sulrail.feature.chat.persistencce.ChatRoomQueryRepository;
import com.codemon.sulrail.feature.chat.persistencce.ChatRoomRepository;
import com.codemon.sulrail.feature.chat.persistencce.ParticipantRepository;
import com.codemon.sulrail.feature.chat.persistencce.po.ChatRoomPo;
import com.codemon.sulrail.feature.chat.presentation.SubscriptionRepository;
import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.ChatErrorCode;
import com.codemon.sulrail.exception.code.CommonErrorCode;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.exception.code.MemberErrorCode;
import com.codemon.sulrail.feature.mate.domain.MateRecruitment;
import com.codemon.sulrail.feature.schedule.persistence.GuestScheduleRepository;
import com.codemon.sulrail.feature.mate.persistence.MateRecruitmentRepository;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatService {
    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomQueryRepository chatRoomQueryRepository;
    private final ParticipantRepository participantRepository;
    private final MemberRepository memberRepository;
    private final MateRecruitmentRepository mateRecruitmentRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final GuestScheduleRepository guestScheduleRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Transactional
    public Long createApplyChatRoom(CreateApplyChatRoomCommand command) {
        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdAndIsDeletedFalseWithHost(command.mateRecruitmentId())
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, command.mateRecruitmentId().toString()));
        Member host = mateRecruitment.getStartPlan().getSchedule().getOwner();
        Member applier = memberRepository.findById(command.applierId())
                .orElseThrow(() -> new SulrailException(MemberErrorCode.NOT_FOUND_MEMBER_ID, command.applierId().toString()));

        Optional<ChatRoom> existingRoom = chatRoomRepository.findApplyChatRoomByRecruitmentAndParticipants(mateRecruitment, List.of(host, applier));
        if (existingRoom.isPresent()) {
            throw new SulrailException(MateErrorCode.FORBIDDEN_ALREADY_APPLY);
        }

        ChatRoom chatRoom = createChatRoom(mateRecruitment, ChatRoomType.APPLY);
        inviteToChatRoom(chatRoom, host);
        inviteToChatRoom(chatRoom, applier);

        return chatRoom.getId();
    }

    @Transactional
    public Long inviteToMateRoom(InviteMateRoomCommand command) {
        MateRecruitment mateRecruitment = mateRecruitmentRepository.findByIdAndIsDeletedFalseWithHost(command.mateRecruitmentId())
                .orElseThrow(() -> new SulrailException(MateErrorCode.NOT_FOUND_RECRUITMENT_ID, command.mateRecruitmentId().toString()));
        Member guest = memberRepository.getReferenceById(command.guestId());

        ChatRoom chatRoom = chatRoomRepository.findRoomByMateRecruitmentAndChatRoomType(mateRecruitment, ChatRoomType.MATE)
                .orElse(createChatRoom(mateRecruitment, ChatRoomType.MATE));

        inviteToChatRoom(chatRoom, mateRecruitment.getStartPlan().getSchedule().getOwner());
        inviteToChatRoom(chatRoom, guest);

        return chatRoom.getId();
    }

    @Transactional(readOnly = true)
    public SearchChatRoomResult searchChatRoom(SearchChatRoomCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member requester = memberRepository.getReferenceById(requesterId);

        List<ChatRoomPo> chatRoomPos = chatRoomQueryRepository.findAllChatRooms(requester, command.chatRoomType());

        return SearchChatRoomResult.of(chatRoomPos);
    }

    @Transactional(readOnly = true)
    public SearchChatRoomIdsResult searchChatRoomIds() {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Member member = memberRepository.getReferenceById(userId);

        List<ChatRoom> chatRooms = chatRoomRepository.findAllByMemberAndIsLeftFalse(member);

        return SearchChatRoomIdsResult.of(chatRooms);
    }

    @Transactional(readOnly = true)
    public SearchChatDetailResult searchChatDetail(Long chatRoomId) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        ChatRoom chatRoom = chatRoomRepository.findRoomByIdWithScheduleOwner(chatRoomId)
                .orElseThrow(() -> new SulrailException(ChatErrorCode.NOT_FOUND_ROOM_ID, chatRoomId.toString()));
        List<Participant> participants = participantRepository.findAllByChatRoomAndIsLeftFalseWithMember(chatRoom);

        Participant requester = participants.stream().filter(p -> p.getMember().getId().equals(requesterId)).findFirst()
                .orElseThrow(() -> new SulrailException(ChatErrorCode.FORBIDDEN_NOT_PARTICIPANT));

        if (chatRoom.getChatRoomType() == ChatRoomType.MATE) {
            Boolean isScheduled = guestScheduleRepository.existsByMateRecruitmentAndScheduleOwner(chatRoom.getMateRecruitment(), requester.getMember());
            return SearchChatDetailResult.mateChatOf(chatRoom, participants, requester, isScheduled);
        }

        Member host = chatRoom.getMateRecruitment().getStartPlan().getSchedule().getOwner();
        Participant applier = participants.stream()
                .filter(p -> !p.getMember().getId().equals(host.getId()))
                .findFirst()
                .orElseThrow(() -> new SulrailException(CommonErrorCode.INTERNAL_SERVER_ERROR));

        Boolean isAccept = participantRepository.existsMateByMemberAndMateRecruitment(applier.getMember().getId(), chatRoom.getMateRecruitment().getId());

        Member other = requester.getId().equals(applier.getId()) ? host : applier.getMember();

        return SearchChatDetailResult.applyChatOf(chatRoom, participants, requester, other.getNickname(), isAccept);
    }

    @Transactional
    public void saveChatMessage(CreateChatMessageCommand command) {
        Member member = memberRepository.getReferenceById(command.senderId());
        ChatRoom chatRoom = chatRoomRepository.getReferenceById(command.ChatRoomId());

        ChatMessage chatMessage = new ChatMessage(
                member,
                chatRoom,
                command.content(),
                command.type(),
                command.sentAt()
        );

        chatMessageRepository.save(chatMessage);
    }

    @Transactional(readOnly = true)
    public SearchChatMessageResult searchChatMessage(SearchChatMessageCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        ChatRoom chatRoom = chatRoomRepository.findById(command.chatRoomId())
                .orElseThrow(() -> new SulrailException(ChatErrorCode.NOT_FOUND_ROOM_ID, command.chatRoomId().toString()));

        Member requester = memberRepository.getReferenceById(requesterId);
        Optional<Participant> participant = participantRepository.findByMemberAndChatRoom(requester, chatRoom);
        if (participant.isEmpty() || participant.get().getIsLeft()) {
            throw new SulrailException(ChatErrorCode.FORBIDDEN_NOT_PARTICIPANT);
        }

        Pageable pageable = PageRequest.of(0, command.size());

        Slice<ChatMessage> messages = chatMessageRepository.findAllBySentAtBeforeOrderBySentAtDesc(
                chatRoom, command.lastSentAt(), participant.get().getJoinedAt(), pageable);

        return SearchChatMessageResult.from(messages);
    }

    @Transactional(readOnly = true)
    public Integer countUnreadMessage() {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Integer count = chatRoomRepository.countUnreadMessage(requesterId);

        return count > 999 ? 999 : count;
    }

    @Transactional
    public void editChatRoom(EditChatRoomCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Optional<Participant> participant = participantRepository.findByMemberIdAndChatRoomId(requesterId, command.id());
        if (participant.isEmpty() || participant.get().getIsLeft()) {
            throw new SulrailException(ChatErrorCode.FORBIDDEN_NOT_PARTICIPANT);
        }

        ChatRoom chatRoom = chatRoomRepository.findById(command.id())
                .orElseThrow(() -> new SulrailException(ChatErrorCode.NOT_FOUND_ROOM_ID, command.id().toString()));

        chatRoom.editTitle(command.title());
    }

    @Transactional
    public void exitFrom(Long charRoomId) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Participant participant = participantRepository.findByMemberIdAndChatRoomId(requesterId, charRoomId)
                .orElseThrow(() -> new SulrailException(ChatErrorCode.NOT_FOUND_PARTICIPANT, charRoomId.toString()));

        participant.exit();

        if (participant.getChatRoom().getChatRoomType() == ChatRoomType.MATE) {
            participant.getChatRoom().getMateRecruitment().freeSeat();
        }
    }

    @Transactional
    public boolean subscribe(String subscriptionId, Long memberId, Long chatRoomId) {
        Boolean existing = participantRepository.existsByChatRoomIdAndMemberIdAndIsLeftFalse(chatRoomId, memberId);
        if (!existing) {
            log.info("존재하지 않는 참가자의 구독 요청: subs={} member={} chatRoom={}", subscriptionId, memberId, chatRoomId);
            return false;
        }

        Subscription subscription = new Subscription(subscriptionId, memberId, chatRoomId);
        subscriptionRepository.save(subscription);

        return true;
    }

    @Transactional
    public boolean visit(String subscriptionId) {
        Optional<Subscription> optionalSubscription = subscriptionRepository.findById(subscriptionId);
        if (optionalSubscription.isEmpty()) {
            return false;
        }
        Subscription subscription = optionalSubscription.get();

        Optional<Participant> optionalParticipant = participantRepository.findByMemberIdAndChatRoomId(subscription.getMemberId(), subscription.getChatRoomId());
        if (optionalParticipant.isEmpty()) {
            return false;
        }
        Participant participant = optionalParticipant.get();

        participant.visit();
        subscriptionRepository.delete(subscription);

        return true;
    }

    private ChatRoom createChatRoom(MateRecruitment mateRecruitment, ChatRoomType chatRoomType) {
        ChatRoom chatRoom = new ChatRoom(mateRecruitment, chatRoomType);

        chatRoomRepository.save(chatRoom);

        return chatRoom;
    }

    private Boolean inviteToChatRoom(ChatRoom chatRoom, Member member) {
        Optional<Participant> existingParticipant = participantRepository.findByMemberAndChatRoom(member, chatRoom);
        if (existingParticipant.isPresent()) {
            if (existingParticipant.get().getIsLeft()) {
                existingParticipant.get().joinToChatRoomAgain();
                return true;
            }
            else {
                return false;
            }
        }

        else {
            Participant participant = new Participant(chatRoom, member);
            participantRepository.save(participant);
        }

        ChatMessage joinMessage = ChatMessage.builder()
                .chatRoom(chatRoom)
                .sender(member)
                .type(MessageType.JOIN)
                .content(null)
                .sentAt(LocalDateTime.now())
                .build();
        chatMessageRepository.save(joinMessage);

        return true;
    }
}
