package com.codemon.sulrail.feature.stamp.persistence;

import com.codemon.sulrail.feature.stamp.domain.Stamp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StampRepository extends JpaRepository<Stamp, Long> {
    interface StationStampSummary {
        Long getStationId();
        String getStationName();
        String getImage();
        Integer getCount();
    }

    @Query("""
        SELECT s.id as stationId,
               s.name as stationName,
               s.image as image,
               COUNT(st.id) as count
        FROM Stamp st
        JOIN st.station s
        WHERE st.member.id = :memberId
        GROUP BY s.id, s.name, s.image
        ORDER BY COUNT(st.id) desc                
        """)
    List<StationStampSummary> findMyStationStampSummaries(Long memberId);

    @Query("SELECT COUNT(DISTINCT s.station.id) " +
            "FROM Stamp s " +
            "WHERE s.member.id = :memberId")
    long countDistinctStationsByMemberId(@Param("memberId") Long memberId);

}
