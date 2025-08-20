package com.codemon.sulrail.feature.region.presentation.response;

import com.codemon.sulrail.feature.region.application.result.SearchRegionResult;

import java.util.List;

public record SearchRegionResponse(
        Boolean success,
        List<Sd> sds
) {
    public static SearchRegionResponse from(SearchRegionResult result) {
        return new SearchRegionResponse(true, result.sds().stream().map(Sd::from).toList());
    }

    record Sd(
            String sdCode,
            String sdName,
            List<Sgg> sggs
    ) {
        public static Sd from(SearchRegionResult.SdResult result) {
            return new Sd(
                    result.sdCode(),
                    result.sdName(),
                    result.sggs() == null ? List.of() : result.sggs().stream().map(Sgg::from).toList()
            );
        }
    }

    record Sgg(
            String sggCode,
            String sggName
    ) {
        public static Sgg from(SearchRegionResult.SggResult result) {
            return new Sgg(result.sggCode(), result.sggName());
        }
    }
}
