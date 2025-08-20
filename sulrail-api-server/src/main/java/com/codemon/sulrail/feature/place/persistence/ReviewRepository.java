package com.codemon.sulrail.feature.place.persistence;

import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.place.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findAllByPlaceAndIsDeletedFalse(Place place);

    interface PlaceReviewAggregate {
        Long getPlaceId();
        Long getTotal();
        Long getPositive();
    }

    @Query("""
        SELECT r.place.id AS placeId,
               COUNT(r) AS total,
               SUM(CASE WHEN r.rating > 3 THEN 1 ELSE 0 END) AS positive
        FROM Review r
        WHERE r.place.id IN :placeIds
        GROUP BY r.place.id
    """)
    List<PlaceReviewAggregate> aggregateByPlaceIds(@Param("placeIds") List<Long> placeIds);
}
