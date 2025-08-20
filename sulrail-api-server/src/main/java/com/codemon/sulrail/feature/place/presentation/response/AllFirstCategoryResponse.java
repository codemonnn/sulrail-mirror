package com.codemon.sulrail.feature.place.presentation.response;

import com.codemon.sulrail.feature.place.application.result.AllFirstCategoryResult;

import java.util.List;

public record AllFirstCategoryResponse(
        boolean success,
        List<Category> categories
) {

    public static AllFirstCategoryResponse from(AllFirstCategoryResult result) {
        List<Category> categoryList = result.categories().stream()
                .map(Category::from)
                .toList();
        return new AllFirstCategoryResponse(result.success(), categoryList);
    }

    public record Category(
            Long id,
            String name
    ) {
        public static Category from(AllFirstCategoryResult.CategoryResult category) {
            return new Category(
                    category.id(),
                    category.name()
            );
        }
    }
}
