package com.codemon.sulrail.domain.usecase.place

import com.codemon.sulrail.domain.entity.place.PlaceCategory
import com.codemon.sulrail.domain.repository.PlaceRepository
import javax.inject.Inject

class GetPlaceCategoriesUseCase @Inject constructor(
    private val placeRepository: PlaceRepository
) {
    suspend operator fun invoke(): Result<List<PlaceCategory>> {
        return placeRepository.getPlaceCategories()
    }
}