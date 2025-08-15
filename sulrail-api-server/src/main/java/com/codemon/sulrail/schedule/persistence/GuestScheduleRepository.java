package com.codemon.sulrail.schedule.persistence;

import com.codemon.sulrail.schedule.domain.GuestSchedule;
import com.codemon.sulrail.mate.domain.MateRecruitment;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.schedule.domain.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface GuestScheduleRepository extends JpaRepository<GuestSchedule, Long> {
    boolean existsByMateRecruitmentAndScheduleOwner(MateRecruitment mateRecruitment, Member member);

    @Query("""
        SELECT gs
        FROM GuestSchedule gs
        JOIN FETCH gs.mateRecruitment
        JOIN FETCH gs.mateRecruitment.startPlan.schedule
        WHERE gs.schedule = :schedule
        AND gs.mateRecruitment.startPlan.date <= :date AND gs.mateRecruitment.endPlan.date >= :date
    """)
    List<GuestSchedule> findAllByScheduleAndDate(Schedule schedule, LocalDate date);
}
