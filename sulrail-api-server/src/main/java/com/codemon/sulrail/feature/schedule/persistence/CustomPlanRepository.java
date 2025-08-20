package com.codemon.sulrail.feature.schedule.persistence;

import com.codemon.sulrail.feature.schedule.domain.CustomPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomPlanRepository extends JpaRepository<CustomPlan, Long> {
}
