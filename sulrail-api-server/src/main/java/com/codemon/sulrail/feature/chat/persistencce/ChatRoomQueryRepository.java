package com.codemon.sulrail.feature.chat.persistencce;

import com.codemon.sulrail.feature.chat.domain.ChatRoomType;
import com.codemon.sulrail.feature.chat.domain.MessageType;
import com.codemon.sulrail.feature.chat.domain.QChatMessage;
import com.codemon.sulrail.feature.chat.domain.QChatRoom;
import com.codemon.sulrail.feature.chat.domain.QParticipant;
import com.codemon.sulrail.feature.chat.persistencce.po.ChatRoomPo;
import com.codemon.sulrail.feature.mate.domain.QMateRecruitment;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.domain.QMember;
import com.codemon.sulrail.feature.schedule.domain.QPlan;
import com.codemon.sulrail.feature.schedule.domain.QSchedule;
import com.querydsl.core.BooleanBuilder;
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
        QMateRecruitment qMateRecruitment = QMateRecruitment.mateRecruitment;
        QParticipant qRequesterParticipant = new QParticipant("requesterParticipant");  // 조회 요청을 보낸 사용자
        QParticipant qOtherParticipant = new QParticipant("otherParticipant");          // 일대일 채팅에서 본인이 아닌 사용자
        QMember qHostMember = new QMember("hostMember");
        QChatMessage qLastMessage = new QChatMessage("lastMessage");
        QChatMessage qUnreadMessage = new QChatMessage("unreadMessage");

        // 대상 채팅 목록 조회
        List<ChatRoomQueryPo> chatRoomQueryPos = jpaQueryFactory
                .select(
                        Projections.constructor(
                                ChatRoomQueryPo.class,
                                qChatRoom.id,
                                title(qChatRoom, qOtherParticipant.member),
                                qChatRoom.chatRoomType,
                                qHostMember.eq(requesterMember),
                                qRequesterParticipant.isMuted,
                                qUnreadMessage.countDistinct(),
                                qLastMessage.sentAt.max()
                        )
                )
                .distinct()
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
                // 읽지 않은 메시지들
                .leftJoin(qUnreadMessage).on(
                        qUnreadMessage.chatRoom.eq(qChatRoom)
                                .and(qUnreadMessage.type.eq(MessageType.CHAT))
                                .and(qUnreadMessage.sentAt.after(qRequesterParticipant.lastVisitedAt))
                )
                .leftJoin(qLastMessage).on(
                        qLastMessage.chatRoom.eq(qChatRoom)
                                .and(qLastMessage.type.eq(MessageType.CHAT))
                                .and(qLastMessage.sentAt.after(qRequesterParticipant.joinedAt))
                )
                .leftJoin(qOtherParticipant).on(
                        qOtherParticipant.chatRoom.eq(qChatRoom)
                                .and(qOtherParticipant.member.ne(requesterMember))
                                .and(qOtherParticipant.chatRoom.chatRoomType.eq(ChatRoomType.APPLY))
                )
                .where(
                        filterType(chatRoomType)
                )
                .groupBy(qChatRoom.id, qChatRoom.title, qChatRoom.chatRoomType, qRequesterParticipant.isMuted, qHostMember.id, qOtherParticipant.member.nickname)
                .orderBy(qLastMessage.sentAt.max().desc().nullsLast())
                .fetch();

        List<Long> targetChatRoomIds = chatRoomQueryPos.stream().map(ChatRoomQueryPo::id).toList();
        Map<Long, LocalDateTime> idToLastSentAt = chatRoomQueryPos.stream()
                .filter(po -> po.sentAt != null)
                .collect(
                        Collectors.toMap(
                                ChatRoomQueryPo::id,
                                ChatRoomQueryPo::sentAt
                        )
                );

        // 사용자 이미지 목록
        Map<Long, List<String>> idToImages = jpaQueryFactory
                .select(qOtherParticipant.chatRoom.id, QMember.member.profile)
                .from(qChatRoom)
                .join(qOtherParticipant).on(qChatRoom.id.eq(qOtherParticipant.chatRoom.id))
                .join(QMember.member).on(QMember.member.eq(qOtherParticipant.member))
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
                                Collectors.mapping(tuple -> tuple.get(QMember.member.profile), Collectors.toList())
                        )
                );

        // 마지막 메시지
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        Map<Long, String> idToLastMessages = jpaQueryFactory
                .select(qLastMessage.chatRoom.id, qLastMessage.content)
                .from(qLastMessage)
                .where(isLastMessage(idToLastSentAt, qLastMessage))
                .fetch()
                .stream()
                .collect(Collectors.toMap(
                        tuple -> tuple.get(qLastMessage.chatRoom.id),
                        tuple -> tuple.get(qLastMessage.content)
                ));

        return chatRoomQueryPos.stream()
                .map(cr -> new ChatRoomPo(
                        new ChatRoomPo.ChatRoom(
                            cr.id(),
                            cr.title(),
                            cr.chatRoomType(),
                            cr.isHost(),
                            cr.isMuted(),
                            cr.unreadCount,
                            idToLastMessages.get(cr.id()),
                            cr.sentAt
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

    private BooleanBuilder isLastMessage(Map<Long, LocalDateTime> idToLastSentAt, QChatMessage qLastMessage) {
        BooleanBuilder condition = new BooleanBuilder();

        for (Map.Entry<Long, LocalDateTime> entry : idToLastSentAt.entrySet()) {
            condition.or(
                    qLastMessage.chatRoom.id.eq(entry.getKey())
                            .and(qLastMessage.sentAt.eq(entry.getValue()))
            );
        }

        return condition;
    }

    public record ChatRoomQueryPo(
            Long id,
            String title,
            ChatRoomType chatRoomType,
            Boolean isHost,
            Boolean isMuted,
            Long unreadCount,
            LocalDateTime sentAt
    ) {}
}
