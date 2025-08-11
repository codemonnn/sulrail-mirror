package com.codemon.sulrail.region.persistence;

import com.codemon.sulrail.region.domain.Region;
import com.codemon.sulrail.region.persistence.po.SggPo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegionRepository extends JpaRepository<Region, Long> {
    @Query("""
        SELECT new com.codemon.sulrail.region.persistence.po.SggPo(SUBSTRING(r.code, 1, 5), r.sdName, r.sggName)
        FROM Region r
        GROUP BY r.sdName, r.sggName, SUBSTRING(r.code, 1, 5)
    """)
    List<SggPo> findAllSgg();
}
