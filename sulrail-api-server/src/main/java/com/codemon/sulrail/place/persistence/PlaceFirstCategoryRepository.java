package com.codemon.sulrail.place.persistence;

import com.codemon.sulrail.place.domain.PlaceFirstCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlaceFirstCategoryRepository extends JpaRepository<PlaceFirstCategory, Long> {
    List<PlaceFirstCategory> findAllByOrderByIdAsc();

}
