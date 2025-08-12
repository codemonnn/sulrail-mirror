package com.codemon.sulrail.schedule.persistence;

import com.codemon.sulrail.schedule.domain.GuestSchedule;
import com.codemon.sulrail.mate.domain.MateRecruitment;
import com.codemon.sulrail.member.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GuestScheduleRepository extends JpaRepository<GuestSchedule, Long> {
    boolean existsByMateRecruitmentAndScheduleOwner(MateRecruitment mateRecruitment, Member member);
}
