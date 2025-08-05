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
import com.querydsl.core.Tuple;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatRoomQueryRepository {
    private final JPAQueryFactory jpaQueryFactory;

    public List<ChatRoomPo> findAllChatRooms(Member member, ChatRoomType chatRoomType) {
        QParticipant qParticipant = QParticipant.participant;
        QChatRoom qChatRoom = QChatRoom.chatRoom;
        QChatMessage qMessage = QChatMessage.chatMessage;
        QMateRecruitment qMateRecruitment = QMateRecruitment.mateRecruitment;
        QMember qMember = QMember.member;

        List<ChatRoomPo.ChatRoom> chatRooms = jpaQueryFactory
                .select(Projections.constructor(ChatRoomPo.ChatRoom.class,
                        qChatRoom.id,
                        qChatRoom.title,
                        qChatRoom.chatRoomType,
                        QSchedule.schedule.owner.eq(member),
                        qParticipant.isMuted,
                        countUnread(),
                        qMessage.content.max(),
                        qMessage.sentAt.max()
                ))
                .from(qParticipant)
                .join(qParticipant.chatRoom, qChatRoom)
                .join(qChatRoom.mateRecruitment, qMateRecruitment)
                .join(qMateRecruitment.startPlan, QPlan.plan)
                .join(qMateRecruitment.startPlan.schedule, QSchedule.schedule)
                .join(QSchedule.schedule.owner, qMember)
                .leftJoin(qMessage).on(qMessage.chatRoom.eq(qChatRoom))
                .where(
                        qParticipant.member.eq(member),
                        qParticipant.isLeft.isFalse(),
                        filterType(chatRoomType)
                )
                .groupBy(qChatRoom.id, qChatRoom.title, qChatRoom.chatRoomType, qParticipant.isMuted)
                .fetch();

        List<Long> chatRoomIds = chatRooms.stream().map(ChatRoomPo.ChatRoom::id).toList();
        List<Tuple> imagesOfParticipants = jpaQueryFactory
                .select(qParticipant.chatRoom.id, qMember.profile)
                .from(qParticipant)
                .join(qParticipant.member, qMember)
                .where(
                        qParticipant.member.ne(member),
                        qParticipant.chatRoom.id.in(chatRoomIds),
                        qParticipant.isLeft.isFalse()
                )
                .orderBy(qParticipant.joinedAt.asc())
                .fetch();

        Map<Long, List<String>> imagesMap = imagesOfParticipants.stream()
                .collect(
                        Collectors.groupingBy(
                                tuple -> tuple.get(qParticipant.chatRoom.id),
                                Collectors.mapping(tuple -> tuple.get(qMember.profile), Collectors.toList())
                        ));

        return chatRooms.stream()
                .map(cr -> new ChatRoomPo(cr, imagesMap.getOrDefault(cr.id(), List.of())))
                .toList();
    }

    private NumberExpression<Integer> countUnread() {
        QParticipant participant = QParticipant.participant;
        QChatMessage message = QChatMessage.chatMessage;

        return new CaseBuilder()
                .when(message.sentAt.gt(participant.lastVisitedAt).and(message.type.eq(MessageType.CHAT)))
                .then(1)
                .otherwise(0)
                .sum();
    }

    private BooleanExpression filterType(ChatRoomType type) {
        return type == null ? null : QChatRoom.chatRoom.chatRoomType.eq(type);
    }
}
