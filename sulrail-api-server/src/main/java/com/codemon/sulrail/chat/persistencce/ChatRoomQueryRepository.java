package com.codemon.sulrail.chat.persistencce;

import com.codemon.sulrail.chat.domain.ChatRoomType;
import com.codemon.sulrail.chat.domain.MessageType;
import com.codemon.sulrail.chat.domain.QChatMessage;
import com.codemon.sulrail.chat.domain.QChatRoom;
import com.codemon.sulrail.chat.domain.QParticipant;
import com.codemon.sulrail.chat.persistencce.po.ChatRoomPo;
import com.codemon.sulrail.mate.domain.QMateRecruitment;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.domain.QMember;
import com.codemon.sulrail.schedule.domain.QPlan;
import com.codemon.sulrail.schedule.domain.QSchedule;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.StringExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class ChatRoomQueryRepository {
    private final JPAQueryFactory jpaQueryFactory;

    public List<ChatRoomPo> findAllChatRooms(Member requesterMember, ChatRoomType chatRoomType) {
        QChatRoom qChatRoom = QChatRoom.chatRoom;
        QChatMessage qMessage = QChatMessage.chatMessage;
        QParticipant qRequesterParticipant = new QParticipant("requesterParticipant");
        QParticipant qOtherParticipant = new QParticipant("otherParticipant");
        QMember qMember = QMember.member;
        QMember qOtherMember = new QMember("otherMember");      // 일대일 채팅방에서 본인을 제외한 상대방
        QMember qHostMember = new QMember("hostMember");;
        QMateRecruitment qMateRecruitment = QMateRecruitment.mateRecruitment;

        // 대상 채팅 목록 조회
        List<ChatRoomQueryPo> chatRoomQueryPos = jpaQueryFactory
                .select(
                        Projections.constructor(
                                ChatRoomQueryPo.class,
                                qChatRoom.id,
                                title(qChatRoom, qOtherParticipant.member),
                                qChatRoom.chatRoomType,
                                qHostMember.eq(requesterMember),
                                qRequesterParticipant.isMuted
                        )
                )
                .from(qChatRoom)
                .join(qRequesterParticipant).on(
                        qRequesterParticipant.chatRoom.eq(qChatRoom)
                                .and(qRequesterParticipant.member.eq(requesterMember))
                                .and(qRequesterParticipant.isLeft.isFalse())
                )
                .join(qMateRecruitment).on(qMateRecruitment.eq(qChatRoom.mateRecruitment))
                .join(QPlan.plan).on(QPlan.plan.eq(qMateRecruitment.startPlan))
                .join(QSchedule.schedule).on(QSchedule.schedule.eq(qMateRecruitment.startPlan.schedule))
                .join(qHostMember).on(qHostMember.eq(QSchedule.schedule.owner))
                .leftJoin(qMessage).on(qMessage.chatRoom.eq(qChatRoom).and(qMessage.type.eq(MessageType.CHAT)))
                .leftJoin(qOtherParticipant).on(
                        qOtherParticipant.chatRoom.eq(qChatRoom)
                                .and(qOtherParticipant.member.ne(requesterMember))
                                .and(qOtherParticipant.chatRoom.chatRoomType.eq(ChatRoomType.APPLY))
                )
                .where(
                        filterType(chatRoomType)
                )
                .groupBy(qChatRoom.id, qChatRoom.title, qChatRoom.chatRoomType, qRequesterParticipant.isMuted, qHostMember.id, qOtherParticipant.member.nickname)
                .orderBy(qMessage.sentAt.max().desc().nullsLast())
                .fetch();

        List<Long> targetChatRoomIds = chatRoomQueryPos.stream().map(ChatRoomQueryPo::id).toList();

        // 사용자 이미지 목록
        Map<Long, List<String>> idToImages = jpaQueryFactory
                .select(qOtherParticipant.chatRoom.id, qMember.profile)
                .from(qChatRoom)
                .join(qOtherParticipant).on(qChatRoom.id.eq(qOtherParticipant.chatRoom.id))
                .join(qMember).on(qMember.eq(qOtherParticipant.member))
                .where(
                        qChatRoom.id.in(targetChatRoomIds),
                        qOtherParticipant.member.ne(requesterMember)
                )
                .orderBy(qOtherParticipant.joinedAt.asc())
                .fetch()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                tuple -> tuple.get(qOtherParticipant.chatRoom.id),
                                Collectors.mapping(tuple -> tuple.get(qMember.profile), Collectors.toList())
                        )
                );

        // 읽지 않은 메시지 개수 & 마지막 메시지 시간
        Map<Long, ChatMessageQueryPo> idToUnreadAndLast = jpaQueryFactory
                .select(qMessage.chatRoom.id, qMessage.count(), qMessage.sentAt.max())
                .from(qChatRoom)
                .join(qRequesterParticipant).on(qRequesterParticipant.chatRoom.eq(qChatRoom))
                .join(qMessage).on(qMessage.chatRoom.eq(qChatRoom))
                .where(
                        qMessage.chatRoom.id.in(targetChatRoomIds),
                        qRequesterParticipant.member.eq(requesterMember),
                        qMessage.sentAt.after(qRequesterParticipant.lastVisitedAt),
                        qMessage.type.eq(MessageType.CHAT)
                )
                .groupBy(qMessage.chatRoom.id)
                .fetch()
                .stream()
                .collect(
                        Collectors.toMap(
                            tuple -> tuple.get(qMessage.chatRoom.id),
                            tuple -> new ChatMessageQueryPo(
                                    tuple.get(qMessage.count()),
                                    tuple.get(qMessage.sentAt.max())
                            )
                        )
                );

        // 마지막 메시지
        Map<Long, String> idToLastMessages = jpaQueryFactory
                .select(qMessage.chatRoom.id, qMessage.content)
                .from(qMessage)
                .where(
                        qMessage.chatRoom.id.in(targetChatRoomIds),
                        qMessage.sentAt.eq(
                                        idToUnreadAndLast
                                                .getOrDefault(qMessage.chatRoom.id, new ChatMessageQueryPo(null, LocalDateTime.now().plusDays(1)))
                                                .sentAt
                        )
                )
                .fetch()
                .stream()
                .collect(Collectors.toMap(
                        tuple -> tuple.get(qMessage.chatRoom.id),
                        tuple -> tuple.get(qMessage.content)
                ));

        log.info(idToLastMessages.toString());

        return chatRoomQueryPos.stream()
                .map(cr -> new ChatRoomPo(
                        new ChatRoomPo.ChatRoom(
                            cr.id(),
                            cr.title(),
                            cr.chatRoomType(),
                            cr.isHost(),
                            cr.isMuted(),
                            idToUnreadAndLast.get(cr.id()) == null ? 0L : idToUnreadAndLast.get(cr.id()).unreadCount,
                            idToLastMessages.get(cr.id()),
                            idToUnreadAndLast.get(cr.id()) == null ? null : idToUnreadAndLast.get(cr.id()).sentAt
                        ),
                        idToImages.getOrDefault(cr.id(), List.of()))
                )
                .toList();
    }

    private StringExpression title(QChatRoom qChatRoom, QMember qOtherMember) {
        return new CaseBuilder()
                .when(qChatRoom.chatRoomType.eq(ChatRoomType.MATE)).then(qChatRoom.title)
                .when(qChatRoom.chatRoomType.eq(ChatRoomType.APPLY)).then(qOtherMember.nickname)
                .otherwise("");
    }

    private BooleanExpression filterType(ChatRoomType type) {
        return type == null ? null : QChatRoom.chatRoom.chatRoomType.eq(type);
    }

    public record ChatRoomQueryPo(
            Long id,
            String title,
            ChatRoomType chatRoomType,
            Boolean isHost,
            Boolean isMuted
    ) {}

    public record ChatMessageQueryPo(
            Long unreadCount,
            LocalDateTime sentAt
    ) {}
}
