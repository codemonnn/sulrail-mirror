package com.codemon.sulrail.place.application.result;

import com.codemon.sulrail.place.domain.PlaceFirstCategory;

import java.util.List;

public record AllFirstCategoryResult(
        boolean success,
        List<Category> categories
) {
    public static AllFirstCategoryResult from(List<PlaceFirstCategory> result) {
        List<Category> resultList = result.stream()
                .map(Category::from)
                .toList();
        return new AllFirstCategoryResult(true, resultList);
    }

    public record Category(
            Long id,
            String name
    ) {
        public static Category from(PlaceFirstCategory category) {
            return new Category(
                    category.getId(),
                    category.getName()
            );
        }
    }
}
