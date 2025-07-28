package com.codemon.sulrail.member.persistence;

import com.codemon.sulrail.member.domain.UsernameIdempotentKey;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsernameIdempotentKeyRepository extends CrudRepository<UsernameIdempotentKey, String> {
}
