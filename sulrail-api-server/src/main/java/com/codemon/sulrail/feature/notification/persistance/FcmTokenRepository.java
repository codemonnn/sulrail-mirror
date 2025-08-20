package com.codemon.sulrail.feature.notification.persistance;

import com.codemon.sulrail.feature.notification.domain.FcmToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FcmTokenRepository extends JpaRepository<FcmToken, Long> {
    @Query("""
        SELECT DISTINCT fcm
        FROM Schedule sc
        JOIN Member m on sc.owner = m
        JOIN FcmToken fcm on fcm.member = m
        WHERE sc.startDate = :day
        AND sc.isDeleted = false
    """)
    List<FcmToken> findAllByScheduleStartAtAndIsDeletedFalse(LocalDate day);

    @Query("""
        SELECT DISTINCT fcm
        FROM Schedule sc
        JOIN Member m on sc.owner = m
        JOIN FcmToken fcm on fcm.member = m
        WHERE sc.endDate = :day
        AND sc.isDeleted = false
    """)
    List<FcmToken> findAllByScheduleEndAtAndIsDeletedFalse(LocalDate day);

    @Query("""
        SELECT DISTINCT fcm
        FROM ChatRoom ch
        JOIN Participant p on p.chatRoom = ch
        JOIN FcmToken fcm on fcm.member = p.member
        JOIN FETCH fcm.member
        WHERE ch.id = :chatRoomId
        AND fcm.member.isDeleted = false
    """)
    List<FcmToken> findAllByChatRoom(Long chatRoomId);

    void deleteAllByMemberId(Long memberId);
}
