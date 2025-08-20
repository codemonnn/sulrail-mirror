package com.codemon.sulrail.feature.schedule.persistence;

import com.codemon.sulrail.feature.schedule.domain.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule,Long> {
    Optional<Schedule> findByIdAndIsDeletedFalse(Long id);

    @Query("SELECT sc FROM Schedule sc JOIN FETCH sc.owner WHERE sc.id = :id AND sc.isDeleted = false")
    Optional<Schedule> findWithOwnerByIdAndIsDeletedFalse(Long id);
}
