package com.codemon.sulrail.place.persistence;

import com.codemon.sulrail.place.domain.ReviewImage;
import com.codemon.sulrail.place.domain.ReviewRecommend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewImageRepository extends JpaRepository<ReviewImage, Long> {
    @Query("""
        select ri
        from ReviewImage ri
        where ri.review.id in :reviewIds and ri.isDeleted = false
        order by ri.review.id asc, ri.sequence asc
    """)
    List<ReviewImage> findAllByReviewIdsOrderBySequence(@Param("reviewIds") List<Long> reviewIds);

}
