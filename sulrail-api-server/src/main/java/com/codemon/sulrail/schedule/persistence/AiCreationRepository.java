package com.codemon.sulrail.schedule.persistence;

import com.codemon.sulrail.schedule.domain.AiCreation;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AiCreationRepository extends CrudRepository<AiCreation, String>{
}
