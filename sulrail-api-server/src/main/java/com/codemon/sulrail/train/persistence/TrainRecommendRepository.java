package com.codemon.sulrail.train.persistence;

import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.schedule.domain.PlacePlan;
import com.codemon.sulrail.schedule.domain.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TrainRecommendRepository extends JpaRepository<PlacePlan, Long> {

    // planId(=PlacePlan.id)로 Place 한 개
    @Query("""
        SELECT pp.place
        FROM PlacePlan pp
        WHERE pp.id = :basePlanId
        """)
    Place findPlaceByBasePlanId(@Param("basePlanId") Long basePlanId);

    // 같은 schedule 내에서 현재 seq보다 뒤의 Plan 중 가장 앞(=다음 플랜) 1개
    Plan findFirstByScheduleIdAndSequenceGreaterThanOrderBySequenceAsc(
            @Param("scheduleId") Long scheduleId,
            @Param("currSeq") double currSeq
    );

    // 같은 schedule 내 첫 Plan (복귀용)
    Plan findFirstByScheduleIdOrderBySequenceAsc(@Param("scheduleId") Long scheduleId);

    // 현재 plan 조회 (서비스 코드에서 사용)
    @Query("""
        SELECT p
        FROM Plan p
        WHERE p.id = :planId
        """)
    Plan findPlanById(@Param("planId") Long planId);
}
