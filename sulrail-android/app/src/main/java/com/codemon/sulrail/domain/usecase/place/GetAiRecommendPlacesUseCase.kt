package com.codemon.sulrail.domain.usecase.place

import com.codemon.sulrail.domain.entity.place.AiRecommendation
import com.codemon.sulrail.domain.repository.PlaceRepository
import java.time.LocalDate
import javax.inject.Inject

class GetAiRecommendPlacesUseCase @Inject constructor(
    private val placeRepository: PlaceRepository
) {
    suspend operator fun invoke(scheduleId: Long, date: LocalDate): Result<List<AiRecommendation>> {
        return placeRepository.getAiRecommendPlaces(scheduleId, date)
    }
}