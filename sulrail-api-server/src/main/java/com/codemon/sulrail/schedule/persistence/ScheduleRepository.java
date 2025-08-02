package com.codemon.sulrail.schedule.persistence;

import com.codemon.sulrail.schedule.domain.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule,Long> {
    Optional<Schedule> findByIdAndIsDeletedFalse(Long id);
}
