package com.codemon.sulrail.place.application.command;

public record PlaceSearchCommand(
        String keyword,
        Long firstCategoryId,
        String code,
        Integer size,
        Long lastPlaceId
) {
}
