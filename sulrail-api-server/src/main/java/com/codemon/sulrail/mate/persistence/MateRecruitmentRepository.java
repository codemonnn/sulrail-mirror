package com.codemon.sulrail.mate.persistence;

import com.codemon.sulrail.mate.domain.MateRecruitment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MateRecruitmentRepository extends JpaRepository<MateRecruitment, Long> {
    @Query("""
        select mr
        from MateRecruitment mr
        join fetch mr.startPlan p
        join fetch mr.endPlan ep
        join fetch p.schedule sc
        join fetch sc.owner o
        where mr.id = :id""")
    Optional<MateRecruitment> findByIdWithHost(Long id);
}
