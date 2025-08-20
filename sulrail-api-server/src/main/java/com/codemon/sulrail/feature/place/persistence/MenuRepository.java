package com.codemon.sulrail.feature.place.persistence;

import com.codemon.sulrail.feature.place.domain.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {
    List<Menu> findAllByPlaceIdAndIsDeletedFalse(Long placeId);

    List<Menu> findByPlaceIdAndIsDeletedFalseOrderByNameAsc(Long placeId);

}
