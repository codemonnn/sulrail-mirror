package com.codemon.sulrail.feature.region.application.result;

import com.codemon.sulrail.feature.region.persistence.po.SggPo;

import java.util.List;

public record SearchRegionResult(
    List<SdResult> sds
) {
    public static SearchRegionResult of(List<List<SggPo>> regions) {
        return new SearchRegionResult(regions.stream().map(SdResult::from).toList());
    }

    public record SdResult(
        String sdCode,
        String sdName,
        List<SggResult> sggs
    ) {
        public static SdResult from(List<SggPo> regions) {
            return new SdResult(
                    regions.getFirst().code().substring(0, 2),
                    regions.getFirst().sdName(),
                    regions.size() == 1 ? null : regions.stream().map(SggResult::from).toList());
        }
    }

    public record SggResult(
        String sggCode,
        String sggName
    ) {
        public static SggResult from(SggPo po) {
            return new SggResult(po.code(), po.sggName());
        }
    }
}
