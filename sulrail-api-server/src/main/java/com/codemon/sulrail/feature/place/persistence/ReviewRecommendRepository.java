package com.codemon.sulrail.feature.place.persistence;

import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.place.domain.Review;
import com.codemon.sulrail.feature.place.domain.ReviewRecommend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ReviewRecommendRepository extends JpaRepository<ReviewRecommend, Long> {
    Optional<ReviewRecommend> findByReviewAndMember(Review review, Member member);

    @Query("""
        select rr.review.id
        from ReviewRecommend rr
        where rr.member.id = :memberId
          and rr.review.id in :reviewIds
          and rr.isDeleted = false
    """)
    Set<Long> findLikedReviewIds(@Param("memberId") Long memberId, @Param("reviewIds") List<Long> reviewIds);
}

