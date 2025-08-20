package com.codemon.sulrail.feature.schedule.persistence;

import com.codemon.sulrail.feature.schedule.persistence.dto.TemporaryScheduleDto;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TemporaryScheduleDtoRepository extends CrudRepository<TemporaryScheduleDto, String> {
}
