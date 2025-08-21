package com.codemon.sulrail.feature.mate.persistence;

import com.codemon.sulrail.feature.mate.persistence.po.MateRecruitmentPo;
import com.codemon.sulrail.feature.mate.domain.GenderFilter;
import com.codemon.sulrail.feature.mate.domain.MateRecruitment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MateRecruitmentRepository extends JpaRepository<MateRecruitment, Long> {
    Optional<MateRecruitment> findByIdAndIsDeletedFalse(Long id);

    @Query("""
        SELECT mr
        FROM MateRecruitment mr
        JOIN FETCH mr.startPlan p
        JOIN FETCH mr.endPlan ep
        JOIN FETCH p.schedule sc
        JOIN FETCH sc.owner o
        WHERE mr.id = :id
        AND mr.isDeleted = false""")
    Optional<MateRecruitment> findByIdAndIsDeletedFalseWithHost(Long id);

    @Query("""
        SELECT count(*) as total_count
        FROM Participant p
        JOIN ChatRoom ch on ch = p.chatRoom
        JOIN MateRecruitment mr on mr = ch.mateRecruitment
        JOIN Plan sp on sp = mr.startPlan
        JOIN Schedule sc on sc = sp.schedule
        WHERE p.member.id = :memberId
          AND ch.chatRoomType = 'MATE'
          AND p.member != sc.owner
          AND (p.isLeft = false or (p.isLeft = true and p.lastUpdatedAt > sp.date))
    """)
    Integer countGuest(Long memberId);

    @Query("""
        SELECT count(*) as total_count
        FROM MateRecruitment mr
        JOIN Plan sp on sp = mr.startPlan
        JOIN Schedule sc on sc = sp.schedule
        WHERE sc.owner.id = :memberId
    """)
    Integer countHost(Long memberId);

    @Query("""
        SELECT new com.codemon.sulrail.feature.mate.persistence.po.MateRecruitmentPo(mr, (b IS NOT NULL))
        FROM MateRecruitment mr
        LEFT JOIN Bookmark b on (b.id.mateRecruitmentId = mr.id AND b.id.memberId = :requesterId)
        JOIN FETCH mr.startPlan
        JOIN FETCH mr.endPlan
        WHERE mr.isClosed = FALSE AND mr.isDeleted = FALSE
        AND (mr.minimumAgeFilter <= :requesterAge AND mr.maximumAgeFilter >= :requesterAge)
        AND (mr.genderFilter = 'ANY' OR (mr.genderFilter = :requesterGender))
        ORDER BY mr.createdAt DESC
    """)
    List<MateRecruitmentPo> findTopByOrderByCreatedAtDesc(Long requesterId, Integer requesterAge, GenderFilter requesterGender, Pageable pageable);

    @Query("""
        SELECT new com.codemon.sulrail.feature.mate.persistence.po.MateRecruitmentPo(mr, (b IS NOT NULL))
        FROM MateRecruitment mr
        LEFT JOIN Bookmark b on (b.id.mateRecruitmentId = mr.id AND b.id.memberId = :requesterId)
        JOIN FETCH mr.startPlan
        WHERE mr.isClosed = FALSE AND mr.isDeleted = FALSE
        AND (mr.minimumAgeFilter <= :requesterAge AND mr.maximumAgeFilter >= :requesterAge)
        AND (mr.genderFilter = 'ANY' OR (mr.genderFilter = :requesterGender))
        ORDER BY mr.startPlan.date DESC
    """)
    List<MateRecruitmentPo> findTopByOrderByStartDateDesc(Long requesterId, Integer requesterAge, GenderFilter requesterGender, Pageable pageable);
}
