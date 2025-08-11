package com.codemon.sulrail.mate.persistence;

import com.codemon.sulrail.mate.domain.MateRecruitment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MateRecruitmentRepository extends JpaRepository<MateRecruitment, Long> {
    Optional<MateRecruitment> findByIdAndIsDeletedFalse(Long id);

    @Query("""
        SELECT mr
        FROM MateRecruitment mr
        JOIN FETCH mr.startPlan p
        JOIN FETCH mr.endPlan ep
        JOIN FETCH p.schedule sc
        JOIN FETCH sc.owner o
        WHERE mr.id = :id
        AND mr.isDeleted = false""")
    Optional<MateRecruitment> findByIdAndIsDeletedFalseWithHost(Long id);
}
