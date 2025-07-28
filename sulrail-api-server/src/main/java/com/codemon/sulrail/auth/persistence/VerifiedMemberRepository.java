package com.codemon.sulrail.auth.persistence;

import com.codemon.sulrail.auth.domain.VerifiedMember;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VerifiedMemberRepository extends CrudRepository<VerifiedMember, String> {
}
