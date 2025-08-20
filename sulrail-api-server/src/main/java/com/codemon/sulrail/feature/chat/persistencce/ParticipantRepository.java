package com.codemon.sulrail.feature.chat.persistencce;

import com.codemon.sulrail.feature.chat.domain.ChatRoom;
import com.codemon.sulrail.feature.chat.domain.Participant;
import com.codemon.sulrail.feature.mate.domain.MateRecruitment;
import com.codemon.sulrail.feature.member.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {
    @Query("""
        SELECT (count(*) > 0)
        FROM Participant p
        JOIN ChatRoom mateChat ON p.chatRoom = mateChat
        WHERE p.member.id = :applierMemberId
        AND mateChat.mateRecruitment.id = :mateRecruitmentId AND mateChat.chatRoomType = 'MATE'
        AND p.isLeft = false
    """)
    Boolean existsMateByMemberAndMateRecruitment(Long applierMemberId, Long mateRecruitmentId);

    Boolean existsByChatRoomIdAndMemberIdAndIsLeftFalse(Long chatRoomId, Long memberId);

    @Query("""
        SELECT COUNT(*)
        FROM Participant p
        LEFT JOIN Participant mateParticipant ON (
            p.member.id = mateParticipant.member.id
            AND mateParticipant.chatRoom.chatRoomType = 'MATE'
            AND mateParticipant.chatRoom.mateRecruitment = p.chatRoom.mateRecruitment
        )
        WHERE p.member.id = :memberId
        AND p.chatRoom.chatRoomType = 'APPLY'
        AND p.isLeft = FALSE
        AND mateParticipant = NULL
    """)
    Integer countCurrentApplication(Long memberId);

    Optional<Participant> findByMemberIdAndChatRoomId(Long memberId, Long chatRoomId);

    @Query("""
        SELECT p
        FROM Participant p
        JOIN FETCH p.chatRoom ch
        JOIN FETCH p.chatRoom.mateRecruitment
        WHERE p.member.id = :memberId
        AND p.chatRoom.chatRoomType = 'MATE'
        AND p.chatRoom.mateRecruitment.id = :mateRecruitmentId
        AND p.isLeft = false
        AND p.chatRoom.mateRecruitment.startPlan.schedule.owner.id != :memberId
    """)
    Optional<Participant> findGuestWithMateByMemberIdAndMateRecruitmentId(Long memberId, Long mateRecruitmentId);

    Optional<Participant> findByMemberAndChatRoom(Member member, ChatRoom chatRoom);

    @Query("""
        SELECT p
        FROM Participant p
        JOIN p.chatRoom ch
        JOIN ch.mateRecruitment mr
        WHERE p.member.id = :memberId
        AND ch.chatRoomType = 'APPLY'
        AND mr.id = :mateRecruitmentId
        AND mr.startPlan.schedule.owner.id != :memberId
        AND p.isLeft = false""")
    Optional<Participant> findApplicantWithMemberAndMateRecruitment(Long memberId, Long mateRecruitmentId);

    @Query("""
        SELECT p
        FROM Participant p
        JOIN ChatRoom mateChat ON p.chatRoom = mateChat
        JOIN MateRecruitment mr ON mateChat.mateRecruitment = mr
        WHERE p.member.id = :memberId
        AND mateChat.mateRecruitment.id = :mateRecruitmentId AND mateChat.chatRoomType = 'MATE'
        AND p.isLeft = FALSE
    """)
    Optional<Participant> findMateByMateRecruitmentIdAndMemberIdAndIsLeftFalse(Long mateRecruitmentId, Long memberId);

    @Query("""
        SELECT p
        FROM Participant p
        JOIN FETCH p.chatRoom
        JOIN FETCH p.member
        WHERE p.chatRoom.mateRecruitment = :mateRecruitment
        AND p.isLeft = false
    """)
    List<Participant> findAllByMateRecruitment(MateRecruitment mateRecruitment);

    @Query("""
        SELECT p
        FROM Participant p
        JOIN FETCH p.member
        WHERE p.chatRoom.mateRecruitment = :mateRecruitment
        AND p.chatRoom.chatRoomType = 'MATE'
        AND p.chatRoom.mateRecruitment.startPlan.schedule.owner != p.member
        AND p.isLeft = false
    """)
    List<Participant> findAllGuestByMateRecruitment(MateRecruitment mateRecruitment);

    @Query("""
        SELECT p
        FROM Participant p
        JOIN FETCH p.chatRoom
        JOIN FETCH p.member
        WHERE p.chatRoom = :chatRoom
        AND p.isLeft = false
    """)
    List<Participant> findAllByChatRoomAndIsLeftFalseWithMember(ChatRoom chatRoom);

    @Query("""
        SELECT p
        FROM Participant p
        JOIN FETCH p.member
        WHERE p.chatRoom.mateRecruitment.id = :mateRecruitmentId
        AND p.chatRoom.chatRoomType = 'MATE'
        AND p.isLeft = FALSE
        AND p.member.id != :reviewerMemberId
        AND p.id NOT IN (
            SELECT mr.reviewee.id
            FROM MateReview mr
            WHERE mr.reviewer.id = :reviewerMemberId
        )
    """)
    List<Participant> findAllReviewees(Long mateRecruitmentId, Long reviewerMemberId);
}
