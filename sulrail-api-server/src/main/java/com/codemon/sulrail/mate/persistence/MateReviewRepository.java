package com.codemon.sulrail.mate.persistence;

import com.codemon.sulrail.mate.domain.MateReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface MateReviewRepository extends JpaRepository<MateReview, Long> {
    @Query("""
        select mr.reviewee.id
        from MateReview mr
        where mr.reviewer.id = :reviewerId
          and mr.reviewee.id in :revieweeIds
          and mr.isDeleted = false
    """)
    Set<Long> findReviewedRevieweeIds(Long reviewerId, Set<Long> revieweeIds);

}
