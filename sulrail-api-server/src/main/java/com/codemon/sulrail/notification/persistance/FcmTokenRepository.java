package com.codemon.sulrail.notification.persistance;

import com.codemon.sulrail.notification.domain.FcmToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FcmTokenRepository extends JpaRepository<FcmToken, Long> {
    @Query("""
        SELECT fcm
        FROM Schedule sc
        JOIN Member m on sc.owner = m
        JOIN FcmToken fcm on fcm.member = m
        WHERE sc.startDate = :day
        AND sc.isDeleted = false
    """)
    List<FcmToken> findAllByScheduleStartAtAndIsDeletedFalse(LocalDate day);

    @Query("""
        SELECT fcm
        FROM Schedule sc
        JOIN Member m on sc.owner = m
        JOIN FcmToken fcm on fcm.member = m
        WHERE sc.endDate = :day
        AND sc.isDeleted = false
    """)
    List<FcmToken> findAllByScheduleEndAtAndIsDeletedFalse(LocalDate day);
}
