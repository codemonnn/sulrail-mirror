package com.codemon.sulrail.member.persistence;

import com.codemon.sulrail.mate.domain.MateRecruitment;
import com.codemon.sulrail.member.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByUsernameAndIsDeletedIsFalse(String username);

    Optional<Member> findByNicknameAndIsDeletedIsFalse(String nickname);

    Optional<Member> findByIdAndIsDeletedFalse(Long id);

    @Query("SELECT m FROM Member m LEFT JOIN FETCH m.receivedReviews WHERE m.id = :id")
    Optional<Member> findByIdWithReceivedReviews(@Param("id") Long id);

    @Query("SELECT o from GuestSchedule gs join gs.schedule s join s.owner o where gs.mateRecruitment = :mateRecruitment")
    List<Member> findAllGuestByMateRecruitment(MateRecruitment mateRecruitment);

    boolean existsByNickname(String nickname);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Member m SET m.sulrailSpeed = m.sulrailSpeed + :speedChange WHERE m.id = :memberId")
    int updateSeolrailSpeed(@Param("memberId") Long memberId, @Param("speedChange") double speedChange);
}
