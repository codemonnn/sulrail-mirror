package com.codemon.sulrail.mate.persistence;

import com.codemon.sulrail.mate.domain.MateRecruitment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MateRecruitmentRepository extends JpaRepository<MateRecruitment, Long> {
}
