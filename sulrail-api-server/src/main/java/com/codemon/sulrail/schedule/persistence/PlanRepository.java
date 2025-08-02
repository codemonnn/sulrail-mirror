package com.codemon.sulrail.schedule.persistence;

import com.codemon.sulrail.schedule.domain.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
    @Query("""
        SELECT p FROM Plan p
        JOIN FETCH p.schedule s
        JOIN FETCH s.owner o
        WHERE p.id = :planId
        """)
    Optional<Plan> findByIdWithScheduleAndMember(Long planId);

    @Query("""
        SELECT  MAX(p.sequence)
        FROM    Plan p
        WHERE   p.schedule.id = :scheduleId AND DATE(p.date) = :date
        """)
    Optional<Double> findMaxSequenceByScheduleIdAndDate(Long scheduleId, LocalDate date);
}
