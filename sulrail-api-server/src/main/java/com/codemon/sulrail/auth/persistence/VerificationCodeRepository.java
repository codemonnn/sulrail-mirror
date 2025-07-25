package com.codemon.sulrail.auth.persistence;

import com.codemon.sulrail.auth.domain.VerificationCode;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VerificationCodeRepository extends CrudRepository<VerificationCode, String> {
}
