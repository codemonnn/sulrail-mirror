package com.codemon.sulrail.domain.usecase.region

import com.codemon.sulrail.domain.entity.region.Region
import com.codemon.sulrail.domain.repository.RegionRepository
import javax.inject.Inject

class GetRegionsUseCase @Inject constructor(
    private val regionRepository: RegionRepository
) {
    suspend operator fun invoke(): Result<Region> {
        return regionRepository.getRegions()
    }
}