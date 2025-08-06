package com.codemon.sulrail.place.presentation.request;

import com.codemon.sulrail.place.application.command.PlaceSearchCommand;
import jakarta.validation.constraints.NotBlank;


public record PlaceSearchRequest(
        @NotBlank(message = "keyword는 필수 입력값입니다.")
        String keyword,
        Long firstCategoryId,
        String code,
        Integer size,
        Long lastPlaceId
) {
    public PlaceSearchCommand toCommand(){
        int validSize = (size != null) ? size : 20;
        return new PlaceSearchCommand(keyword, firstCategoryId, code, validSize, lastPlaceId);
    }
}
