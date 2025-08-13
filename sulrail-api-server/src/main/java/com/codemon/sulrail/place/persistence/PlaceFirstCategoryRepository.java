package com.codemon.sulrail.place.persistence;

import com.codemon.sulrail.place.domain.PlaceFirstCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaceFirstCategoryRepository extends JpaRepository<PlaceFirstCategory, Long> {
    List<PlaceFirstCategory> findAllByOrderByIdAsc();

}
