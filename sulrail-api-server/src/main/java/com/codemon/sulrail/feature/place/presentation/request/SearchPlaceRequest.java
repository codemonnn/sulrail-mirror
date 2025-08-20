package com.codemon.sulrail.feature.place.presentation.request;

import com.codemon.sulrail.feature.place.application.command.SearchPlaceCommand;
import jakarta.validation.constraints.NotBlank;


public record SearchPlaceRequest(
        @NotBlank(message = "keyword는 필수입니다")
        String keyword,
        Long firstCategoryId,
        String regionCode,
        Double lastRelevanceScore,
        Long lastPlaceId,
        Integer pageSize
) {
    public SearchPlaceCommand toCommand(){
        return new SearchPlaceCommand(keyword, firstCategoryId, regionCode, lastRelevanceScore, lastPlaceId, pageSize);
    }
}
