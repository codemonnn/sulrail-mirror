package com.codemon.sulrail.auth.persistence;

import com.codemon.sulrail.auth.domain.BlackAccessToken;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BlackAccessTokenRepository extends CrudRepository<BlackAccessToken, String> {
}
