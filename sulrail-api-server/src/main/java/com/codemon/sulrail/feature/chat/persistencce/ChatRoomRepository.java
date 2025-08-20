package com.codemon.sulrail.feature.chat.persistencce;

import com.codemon.sulrail.feature.chat.domain.ChatRoom;
import com.codemon.sulrail.feature.chat.domain.ChatRoomType;
import com.codemon.sulrail.feature.mate.domain.MateRecruitment;
import com.codemon.sulrail.feature.member.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
    @Query("""
        SELECT cr
        FROM ChatRoom cr
        JOIN Participant p ON p.chatRoom = cr
        WHERE cr.chatRoomType = 'APPLY'
          AND cr.mateRecruitment = :mateRecruitment
          AND p.member IN :participants
        GROUP BY cr.id
        HAVING COUNT(DISTINCT p.member) = 2""")
    Optional<ChatRoom> findApplyChatRoomByRecruitmentAndParticipants(MateRecruitment mateRecruitment, List<Member> participants);

    Optional<ChatRoom> findRoomByMateRecruitmentAndChatRoomType(MateRecruitment mateRecruitment, ChatRoomType chatRoomType);

    @Query("""
        SELECT ch
        FROM ChatRoom ch
        JOIN FETCH ch.mateRecruitment mr
        JOIN FETCH mr.startPlan sp
        JOIN FETCH sp.schedule sc
        JOIN FETCH sc.owner o
        WHERE ch.id = :id
    """)
    Optional<ChatRoom> findRoomByIdWithScheduleOwner(Long id);

    @Query("SELECT ch FROM Participant p JOIN  p.chatRoom ch WHERE p.member = :member AND p.isLeft = false")
    List<ChatRoom> findAllByMemberAndIsLeftFalse(Member member);

    @Query("""
        select count(cm)
        from ChatRoom cr
        join Participant p on p.chatRoom = cr
        join ChatMessage cm on cm.chatRoom = cr
        and p.member.id = :memberId and p.isLeft = false
        and cm.sentAt > p.lastVisitedAt
    """)
    Integer countUnreadMessage(Long memberId);
}
