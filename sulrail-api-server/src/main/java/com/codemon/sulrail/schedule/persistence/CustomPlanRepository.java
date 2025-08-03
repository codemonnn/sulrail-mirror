package com.codemon.sulrail.schedule.persistence;

import com.codemon.sulrail.schedule.domain.CustomPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomPlanRepository extends JpaRepository<CustomPlan, Long> {
}
