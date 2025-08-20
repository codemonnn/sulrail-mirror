package com.codemon.sulrail.train.persistence;

import com.codemon.sulrail.train.domain.TrainSchedule;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TrainScheduleRepository extends CrudRepository<TrainSchedule, String> {
}
