package com.codemon.sulrail.train.persistence;

import com.codemon.sulrail.train.domain.StationAdjacency;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StationAdjacencyRepository extends CrudRepository<StationAdjacency, String> {
}
