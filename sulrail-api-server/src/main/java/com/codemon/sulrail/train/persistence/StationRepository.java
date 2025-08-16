package com.codemon.sulrail.train.persistence;

import com.codemon.sulrail.train.domain.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Collection;
import java.util.Optional;


import java.util.List;

@Repository
public interface StationRepository extends JpaRepository<Station, Long> {

    @Query("""
        SELECT s
        FROM Station s
        JOIN FETCH s.region r
        WHERE r.code LIKE CONCAT(:regionCode, '%')
        """)
    List<Station> findAllByRegionCode(String regionCode);
    List<Station> findByCodeIn(Collection<String> codes);
    Optional<Station> findByCode(String code);

    @Query(value = """
        SELECT *
        FROM station s
        ORDER BY ST_Distance_Sphere(POINT(s.longitude, s.latitude), (
                SELECT POINT(p.longitude, p.latitude)
                FROM place p
                    JOIN region r ON p.region_id = r.region_id
                WHERE r.code LIKE CONCAT(:regionCode, '%')
                limit 1
            ))
        limit 1
        """, nativeQuery = true)
    Station findNearestByRegionCode(String regionCode);

    @Query(value = """
        SELECT t.station_id   AS stationId,
                             t.station_name AS stationName
                      FROM (
                          SELECT st.station_id,
                                 st.name AS station_name,
                                 ST_Distance_Sphere(point(:lon, :lat), point(st.longitude, st.latitude)) AS dist
                          FROM station st
                          WHERE st.latitude  BETWEEN :minLat AND :maxLat
                            AND st.longitude BETWEEN :minLon AND :maxLon
                      ) t
                      WHERE t.dist <= :radius
                      ORDER BY t.dist ASC
                      LIMIT 1
        """, nativeQuery = true)
    Long findNearestIdWithinRadiusInBox(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("minLat") double minLat,
            @Param("maxLat") double maxLat,
            @Param("minLon") double minLon,
            @Param("maxLon") double maxLon,
            @Param("radius") double radiusMeters
    );

    @Query("""
    SELECT st
    FROM Station st
    WHERE EXISTS (
        SELECT 1 FROM Stamp sp
        WHERE sp.station = st AND sp.member.id = :memberId
    )
    ORDER BY st.name ASC
    """)
    List<Station> findStationsStampedBy(@Param("memberId") Long memberId);

    // 아직 못 찍은 역들
    @Query("""
    SELECT st
    FROM Station st
    WHERE NOT EXISTS (
        SELECT 1 FROM Stamp sp
        WHERE sp.station = st AND sp.member.id = :memberId
    )
    ORDER BY st.name ASC
    """)
    List<Station> findStationsNotStampedBy(@Param("memberId") Long memberId);
}
