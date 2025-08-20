package com.codemon.sulrail.feature.train.persistence;

import com.codemon.sulrail.feature.train.domain.StationAdjacency;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StationAdjacencyRepository extends CrudRepository<StationAdjacency, String> {
}
