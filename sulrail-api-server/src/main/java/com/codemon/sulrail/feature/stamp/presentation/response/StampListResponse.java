package com.codemon.sulrail.feature.stamp.presentation.response;

import com.codemon.sulrail.feature.stamp.application.result.StampListResult;

import java.util.List;

public record StampListResponse(
        boolean success,
        List<StampListResult.MyStampResult> myStamps,
        List<StampListResult.NotMyStampResult> notMyStamps
) {
    public static StampListResponse from(StampListResult result){
        return new StampListResponse(
                true,
                result.myStamps(),
                result.notMyStamps()
        );
    }
}
