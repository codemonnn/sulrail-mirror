package com.codemon.sulrail.member.persistence;

import com.codemon.sulrail.member.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByUsernameAndIsDeletedIsFalse(String username);

    Optional<Member> findByNicknameAndIsDeletedIsFalse(String nickname);

    @Query("SELECT m FROM Member m LEFT JOIN FETCH m.receivedReviews WHERE m.id = :id")
    Optional<Member> findByIdWithReceivedReviews(@Param("id") Long id);
}
