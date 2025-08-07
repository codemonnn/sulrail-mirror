package com.codemon.sulrail.place.persistence;

import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
}
