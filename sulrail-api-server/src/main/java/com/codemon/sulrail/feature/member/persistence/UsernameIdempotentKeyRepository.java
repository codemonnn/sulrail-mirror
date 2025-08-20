package com.codemon.sulrail.feature.member.persistence;

import com.codemon.sulrail.feature.member.domain.UsernameIdempotentKey;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsernameIdempotentKeyRepository extends CrudRepository<UsernameIdempotentKey, String> {
    Optional<UsernameIdempotentKey> findByUsername(String username);
}
