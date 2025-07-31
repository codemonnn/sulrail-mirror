package com.codemon.sulrail.schedule.persistence;

import com.codemon.sulrail.schedule.domain.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
}
