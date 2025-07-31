package com.codemon.sulrail.train.persistence;

import com.codemon.sulrail.train.domain.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StationRepository extends JpaRepository<Station, Long> {


}
