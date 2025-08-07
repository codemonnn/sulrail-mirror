package com.codemon.sulrail.domain.usecase.place

import com.codemon.sulrail.domain.entity.place.PlaceDetail
import com.codemon.sulrail.domain.repository.PlaceRepository
import javax.inject.Inject

class GetPlaceDetailUseCase @Inject constructor(
    private val placeRepository: PlaceRepository
) {
    suspend operator fun invoke(placeId: Long): Result<PlaceDetail> {
        return placeRepository.getPlaceDetail(placeId)
    }
}