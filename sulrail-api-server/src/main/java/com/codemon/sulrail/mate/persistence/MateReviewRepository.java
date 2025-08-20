package com.codemon.sulrail.mate.persistence;

import com.codemon.sulrail.mate.domain.MateReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface MateReviewRepository extends JpaRepository<MateReview, Long> {
}
