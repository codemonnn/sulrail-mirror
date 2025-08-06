package com.codemon.sulrail.domain.usecase.place

import com.codemon.sulrail.domain.entity.place.PlaceDetail
import com.codemon.sulrail.domain.entity.place.PlaceSearchFilter
import com.codemon.sulrail.domain.repository.PlaceRepository
import javax.inject.Inject

class GetPlaceListUseCase @Inject constructor(
    private val placeRepository: PlaceRepository
) {
    suspend operator fun invoke(filter: PlaceSearchFilter): Result<List<PlaceDetail>> {
        return placeRepository.getPlaces(filter)
    }
}