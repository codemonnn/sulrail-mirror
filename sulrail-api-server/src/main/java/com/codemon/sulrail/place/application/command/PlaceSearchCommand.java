package com.codemon.sulrail.place.application.command;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public record PlaceSearchCommand(
        String keyword,
        Long firstCategoryId,
        String code,
        Integer size,
        Long lastPlaceId
) {
    public Pageable toPageable(){
        return PageRequest.of(0, this.size());
    }

}
