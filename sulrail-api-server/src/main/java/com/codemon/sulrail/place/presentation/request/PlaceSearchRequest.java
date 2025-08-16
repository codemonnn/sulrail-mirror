package com.codemon.sulrail.place.presentation.request;

import com.codemon.sulrail.place.application.command.PlaceSearchCommand;
import jakarta.validation.constraints.NotBlank;


public record PlaceSearchRequest(
        @NotBlank(message = "keyword는 필수입니다")
        String keyword,
        Long firstCategoryId,
        String regionCode,
        Double lastRelevanceScore,
        Long lastPlaceId,
        Integer pageSize
) {
    public PlaceSearchCommand toCommand(){
        return new PlaceSearchCommand(keyword, firstCategoryId, regionCode, lastRelevanceScore, lastPlaceId, pageSize);
    }
}
