package com.codemon.sulrail.feature.region.persistence;

import com.codemon.sulrail.feature.region.domain.Region;
import com.codemon.sulrail.feature.region.persistence.po.SggPo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegionRepository extends JpaRepository<Region, Long> {
    @Query("""
        SELECT new com.codemon.sulrail.feature.region.persistence.po.SggPo(
            CASE
                WHEN SUBSTRING(r.code, 1, 2) IN ('11', '26', '27', '28', '29', '30', '31', '36') THEN SUBSTRING(r.code, 1, 2)
                ELSE SUBSTRING(r.code, 1, 5)
            END,
            r.sdName,
            CASE
                WHEN SUBSTRING(r.code, 1, 2) IN ('11', '26', '27', '28', '29', '30', '31', '36') THEN ''
                ELSE r.sggName
            END)
        FROM Region r
        GROUP BY
            CASE
                WHEN SUBSTRING(r.code, 1, 2) IN ('11', '26', '27', '28', '29', '30', '31', '36') THEN SUBSTRING(r.code, 1, 2)
                ELSE SUBSTRING(r.code, 1, 5)
            END,
            r.sdName,
            CASE
                WHEN SUBSTRING(r.code, 1, 2) IN ('11', '26', '27', '28', '29', '30', '31', '36') THEN ''
                ELSE r.sggName
            END
    """)
    List<SggPo> findAllSgg();
}
