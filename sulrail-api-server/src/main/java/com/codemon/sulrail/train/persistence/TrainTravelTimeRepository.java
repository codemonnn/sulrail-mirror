package com.codemon.sulrail.train.persistence;

import com.codemon.sulrail.train.domain.TrainSectionTime;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TrainTravelTimeRepository extends CrudRepository<TrainSectionTime, String> {
}
