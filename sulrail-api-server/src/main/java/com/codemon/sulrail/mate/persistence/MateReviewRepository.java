package com.codemon.sulrail.mate.persistence;

import com.codemon.sulrail.mate.domain.MateReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MateReviewRepository extends JpaRepository<MateReview, Long> {
    
}
