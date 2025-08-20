package com.codemon.sulrail.feature.schedule.persistence;

import com.codemon.sulrail.feature.schedule.domain.Plan;
import com.codemon.sulrail.feature.schedule.domain.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
    @Query("""
        SELECT p FROM Plan p
        JOIN FETCH p.schedule s
        JOIN FETCH s.owner o
        WHERE p.id = :planId
        AND p.isDeleted = false
        """)
    Optional<Plan> findByIdAndIsDeletedFalseWithScheduleAndMember(Long planId);

    @Query("""
        SELECT  MAX(p.sequence)
        FROM    Plan p
        WHERE   p.schedule.id = :scheduleId AND DATE(p.date) = :date
        """)
    Optional<Double> findMaxSequenceByScheduleIdAndDate(Long scheduleId, LocalDate date);

    Optional<Plan> findByIdAndIsDeletedFalse(Long id);

    @Query("""
        SELECT p
        FROM Plan p
        WHERE p.schedule.owner.id = :memberId
        AND ((p.date = :date AND p.startTime > :time) OR (p.date > :date))
        ORDER BY p.date asc, p.startTime asc
        LIMIT 1
    """)
    Optional<Plan> findClosestByScheduleOwnerAndDateTime(Long memberId, LocalDate date, LocalTime time);

    @Query("""
        SELECT  p.sequence AS sequence
        FROM    Plan p
        WHERE   p.schedule.id = :scheduleId
            AND DATE(p.date) = :date
            AND p.sequence < :anchorSequence
            AND p.isDeleted = false
        ORDER BY p.sequence DESC
        LIMIT 1
        """)
    Optional<Double> findPrevSequence(Long scheduleId, LocalDate date, Double anchorSequence);

    @Query("""
        SELECT  p.sequence AS sequence
        FROM    Plan p
        WHERE   p.schedule.id = :scheduleId
            AND DATE(p.date) = :date
            AND p.sequence > :anchorSequence
            AND p.isDeleted = false
        ORDER BY p.sequence ASC
        LIMIT 1
        """)
    Optional<Double> findNextSequence(Long scheduleId, LocalDate date, Double anchorSequence);

    List<Plan> findAllByScheduleAndIsDeletedFalseOrderByDateAscSequenceAsc(Schedule schedule);


    @Query("""
        SELECT p
        FROM Plan p
        WHERE p.schedule = :schedule
        AND p.date = :date
        AND p.sequence <= :endPlanSequence
        AND p.isDeleted = false
        ORDER BY p.sequence ASC
        """)
    List<Plan> findAllByMateRecruitmentAndIsDeletedFalseAndDateOrderBySequenceAsc(Schedule schedule, LocalDate date, Double endPlanSequence);

    @Query("""
        SELECT p
        FROM Plan p
        WHERE p.schedule = :schedule
        AND (
            (p.date = :startDate AND p.sequence >= :startSequence)
            OR (p.date > :startDate AND p.date < :endDate)
            OR (p.date = :endDate AND p.sequence <= :endSequence)
        )
        AND p.isDeleted = false
        ORDER BY p.date ASC, p.sequence ASC
    """)
    List<Plan> findAllByMateRecruitmentOrderByDateAscSequenceAsc(Schedule schedule, LocalDate startDate, LocalDate endDate, Double startSequence, Double endSequence);

    List<Plan> findAllByScheduleAndDateEqualsAndIsDeletedIsFalse(Schedule schedule, LocalDate date);
}
