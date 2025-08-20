package com.codemon.sulrail.feature.place.application.result;

import com.codemon.sulrail.feature.place.domain.PlaceFirstCategory;

import java.util.List;

public record AllFirstCategoryResult(
        boolean success,
        List<CategoryResult> categories
) {
    public static AllFirstCategoryResult from(List<PlaceFirstCategory> categories) {
        List<CategoryResult> resultList = categories.stream()
                .map(CategoryResult::from)
                .toList();
        return new AllFirstCategoryResult(true, resultList);
    }

    public record CategoryResult(
            Long id,
            String name
    ) {
        public static CategoryResult from(PlaceFirstCategory category) {
            return new CategoryResult(
                    category.getId(),
                    category.getName()
            );
        }
    }
}
