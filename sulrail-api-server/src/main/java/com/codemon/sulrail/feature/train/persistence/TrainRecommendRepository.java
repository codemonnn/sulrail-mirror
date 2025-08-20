package com.codemon.sulrail.feature.train.persistence;

import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.schedule.domain.PlacePlan;
import com.codemon.sulrail.feature.schedule.domain.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TrainRecommendRepository extends JpaRepository<PlacePlan, Long> {
    @Query("""
        SELECT pp.place
        FROM PlacePlan pp
        WHERE pp.id = :basePlanId
        """)
    Place findPlaceByBasePlanId(@Param("basePlanId") Long basePlanId);

    Plan findFirstByScheduleIdAndSequenceGreaterThanOrderBySequenceAsc(
            @Param("scheduleId") Long scheduleId,
            @Param("currSeq") double currSeq
    );

    Plan findFirstByScheduleIdOrderBySequenceAsc(@Param("scheduleId") Long scheduleId);

    @Query("""
        SELECT p
        FROM Plan p
        WHERE p.id = :planId
        """)
    Plan findPlanById(@Param("planId") Long planId);
}
