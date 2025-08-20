package com.codemon.sulrail.feature.train.persistence;

import com.codemon.sulrail.feature.train.domain.TrainSchedule;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TrainScheduleRepository extends CrudRepository<TrainSchedule, String> {
}
