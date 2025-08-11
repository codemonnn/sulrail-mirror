package com.codemon.sulrail.region.application;

import com.codemon.sulrail.region.application.result.SearchRegionResult;
import com.codemon.sulrail.region.persistence.RegionRepository;
import com.codemon.sulrail.region.persistence.po.SggPo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class RegionService {
    private final RegionRepository regionRepository;

    @Transactional(readOnly = true)
    public SearchRegionResult searchRegions() {
        List<SggPo> pos = regionRepository.findAllSgg();

        Map<String, Integer> sdToSgg = new HashMap<>();
        List<List<SggPo>> sggs = new ArrayList<>();
        for (SggPo po : pos) {
            if (!sdToSgg.containsKey(po.sdName())) {
                sdToSgg.put(po.sdName(), sggs.size());
                sggs.add(new ArrayList<>());
            }

            sggs.get(sdToSgg.get(po.sdName())).add(po);
        }

        return SearchRegionResult.of(sggs);
    }
}
