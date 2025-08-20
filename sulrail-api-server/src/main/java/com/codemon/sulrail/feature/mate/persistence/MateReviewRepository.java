package com.codemon.sulrail.feature.mate.persistence;

import com.codemon.sulrail.feature.mate.domain.MateReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MateReviewRepository extends JpaRepository<MateReview, Long> {
}
