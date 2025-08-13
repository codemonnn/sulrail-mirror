package com.codemon.sulrail.train.persistence;

import com.codemon.sulrail.train.domain.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Collection;
import java.util.Optional;


import java.util.List;

@Repository
public interface StationRepository extends JpaRepository<Station, Long> {

    @Query("""
        SELECT s
        FROM Station s
        JOIN s.region r
        WHERE r.code LIKE CONCAT(:regionCode, '%')
        """)
    List<Station> findAllByRegionCode(String regionCode);
    List<Station> findByCodeIn(Collection<String> codes);
    Optional<Station> findByCode(String code);
}
